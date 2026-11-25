package com.antibrainrot.app.filtering.scripts

import com.antibrainrot.app.domain.model.PlatformId

object FilterScripts {

    fun buildInjectionScript(
        platformId: PlatformId,
        selectors: List<String>,
        blockedRouteRegexStrings: List<String>
    ): String {
        val individualSelectors = selectors
            .flatMap { it.split(",") }
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val selectorsArrayJson = individualSelectors.joinToString(
            prefix = "[",
            postfix = "]",
            separator = ", "
        ) { "\"${it.replace("\\", "\\\\").replace("\"", "\\\"")}\"" }

        val regexArrayJson = blockedRouteRegexStrings.joinToString(
            prefix = "[",
            postfix = "]",
            separator = ", "
        ) { "\"${it.replace("\\", "\\\\").replace("\"", "\\\"")}\"" }

        return """
            (function() {
                'use strict';
                if (window.__antiBrainrotObserver) {
                    try { window.__antiBrainrotObserver.disconnect(); } catch(e) {}
                }

                window.__antiBrainrotPlatform = '${platformId.id}';
                window.__antiBrainrotHiddenCount = 0;

                // 1. Inject Style sheet for instant hiding (each selector independently so one syntax error never breaks others)
                const styleId = 'anti-brainrot-filter-style';
                let styleEl = document.getElementById(styleId);
                if (!styleEl) {
                    styleEl = document.createElement('style');
                    styleEl.id = styleId;
                    (document.head || document.documentElement).appendChild(styleEl);
                }
                const selectorList = $selectorsArrayJson;
                if (selectorList.length > 0) {
                    try {
                        styleEl.textContent = selectorList.map(function(s) {
                            return s + ' { display: none !important; visibility: hidden !important; height: 0 !important; max-height: 0 !important; overflow: hidden !important; pointer-events: none !important; opacity: 0 !important; }';
                        }).join('\n');
                    } catch(e) {}
                }

                function isDirectReelPage() {
                    const path = (window.location.pathname || '').trim();
                    // 1. Direct Reel URL route: /reel/<shortcode>/ or /reels/<shortcode>/
                    if (/^\/reels?\/[A-Za-z0-9_-]+\/?$/i.test(path)) {
                        return true;
                    }
                    // 2. Direct shared Reel viewer modal overlay inside direct messages (/direct/...)
                    // Strictly scoped to the active modal/viewer container enclosing the Close button
                    if (path.indexOf('/direct/') !== -1) {
                        const closeBtns = document.querySelectorAll('svg[aria-label="Close"], [aria-label="Close"]');
                        for (let b = 0; b < closeBtns.length; b++) {
                            const closeBtn = closeBtns[b];
                            // 1. Check for semantic dialog / modal container enclosing this close button.
                            // Note: role="presentation" is intentionally excluded because frameworks (e.g. React/Instagram)
                            // frequently apply it to general layout wrappers that enclose both the viewer and the chat history.
                            let container = closeBtn.closest('[role="dialog"], [aria-modal="true"]');
                            if (!container) {
                                // 2. Find lowest common ancestor containing video, stopping before page layout boundaries
                                let curr = closeBtn.parentElement;
                                let depth = 0;
                                while (curr && curr !== document.body && depth < 8) {
                                    if (curr.tagName === 'MAIN' || curr.tagName === 'SECTION' || curr.getAttribute('role') === 'main') {
                                        break;
                                    }
                                    if (curr.querySelector('video')) {
                                        container = curr;
                                        break;
                                    }
                                    curr = curr.parentElement;
                                    depth++;
                                }
                            }
                            if (container && container.querySelector('video')) {
                                // Reel-specific signals must be strictly scoped INSIDE this active viewer:
                                // 1. Links to Reel routes: a[href*="/reel/"] or a[href*="/reels/"]
                                // 2. Or explicit Reel labels: [aria-label*="reel" i]
                                // Content in the underlying chat history outside this container is NEVER inspected.
                                const hasReelLink = container.querySelector('a[href*="/reel/"], a[href*="/reels/"]') !== null;
                                const hasReelLabel = container.querySelector('[aria-label*="reel" i]') !== null;
                                if (hasReelLink || hasReelLabel) {
                                    return true;
                                }
                            }
                        }
                    }
                    return false;
                }

                // 2. Client-side Route Filter
                const blockedPatterns = $regexArrayJson.map(p => new RegExp(p, 'i'));
                function checkRoute() {
                    const currentUrl = window.location.href;

                    // Allow initial direct single Reel URL on Instagram; block subsequent reels
                    if ('${platformId.id}' === 'instagram') {
                        if (isDirectReelPage()) {
                            if (!window.__antiBrainrotAllowedReelPath) {
                                window.__antiBrainrotAllowedReelPath = window.location.pathname;
                            }
                            if (window.location.pathname === window.__antiBrainrotAllowedReelPath) {
                                return false; // Allowed initial reel!
                            } else {
                                console.warn('[AntiBrainrot] Subsequent Reel URL blocked');
                                triggerNextReelBlock('url_changed_to_subsequent_reel');
                                return true;
                            }
                        } else {
                            // Ensure scrolling is unlocked on normal Instagram pages (profile, search, messaging, feed)
                            try {
                                document.documentElement.style.removeProperty('overflow');
                                document.body.style.removeProperty('overflow');
                            } catch(e) {}
                        }
                    }

                    for (let i = 0; i < blockedPatterns.length; i++) {
                        if (blockedPatterns[i].test(currentUrl)) {
                            console.warn('[AntiBrainrot] Blocked route detected');
                            window.location.replace('https://antibrainrot.local/blocked?platform=' + encodeURIComponent('${platformId.id}') + '&url=' + encodeURIComponent(currentUrl));
                            return true;
                        }
                    }
                    return false;
                }

                // Check on script load
                if (checkRoute()) return;

                // Hook History API for Single Page Applications (SPA)
                if (!window.__antiBrainrotHistoryHooked) {
                    window.__antiBrainrotHistoryHooked = true;
                    const origPushState = history.pushState;
                    history.pushState = function() {
                        const res = origPushState.apply(this, arguments);
                        setTimeout(checkRoute, 10);
                        return res;
                    };
                    const origReplaceState = history.replaceState;
                    history.replaceState = function() {
                        const res = origReplaceState.apply(this, arguments);
                        setTimeout(checkRoute, 10);
                        return res;
                    };
                    window.addEventListener('popstate', checkRoute);
                    window.addEventListener('hashchange', checkRoute);
                }

                // 3. Debounced DOM cleaner
                let filterDebounceTimeout = null;

                function applyDomFilter() {
                    // Part A: Generic selector query
                    for (let s = 0; s < selectorList.length; s++) {
                        const sel = selectorList[s];
                        if (!sel) continue;
                        try {
                            const elements = document.querySelectorAll(sel);
                            elements.forEach(function(el) {
                                el.style.setProperty('display', 'none', 'important');
                                el.setAttribute('data-antibrainrot-hidden', 'true');

                                // Also hide parent nav item if this is a nav link
                                const parentNavItem = el.closest('ytm-pivot-bar-item-renderer, [role="tab"], [role="link"], [role="listitem"], li');
                                if (parentNavItem && parentNavItem !== el) {
                                    parentNavItem.style.setProperty('display', 'none', 'important');
                                    parentNavItem.setAttribute('data-antibrainrot-hidden', 'true');
                                }
                            });
                        } catch(err) {}
                    }

                    // Part B: Deep platform-specific heuristic cleanup
                    try {
                        const currentPlatform = '${platformId.id}';
                        if (currentPlatform === 'youtube') {
                            // YouTube Mobile Pivot Bar: Find any navigation tab mentioning Shorts
                            document.querySelectorAll('ytm-pivot-bar-item-renderer, ytm-pivot-bar-renderer > *').forEach(function(item) {
                                const text = (item.textContent || '').trim().toLowerCase();
                                const aria = (item.getAttribute('aria-label') || '').toLowerCase();
                                const tabId = (item.getAttribute('tab-identifier') || '').toLowerCase();
                                const hasShortsLink = item.querySelector('a[href*="/shorts"]') !== null || (item.getAttribute('href') || '').indexOf('/shorts') !== -1;
                                if (text === 'shorts' || aria.indexOf('shorts') !== -1 || tabId.indexOf('shorts') !== -1 || hasShortsLink) {
                                    item.style.setProperty('display', 'none', 'important');
                                    item.setAttribute('data-antibrainrot-hidden', 'true');
                                }
                            });

                            // Remove 2nd child of pivot bar if it corresponds to Shorts
                            const pivotBar = document.querySelector('ytm-pivot-bar-renderer');
                            if (pivotBar && pivotBar.children && pivotBar.children.length >= 2) {
                                const second = pivotBar.children[1];
                                const secondText = (second.textContent || '').trim().toLowerCase();
                                const secondAria = (second.getAttribute('aria-label') || '').toLowerCase();
                                if (secondText === 'shorts' || secondAria.indexOf('shorts') !== -1 || second.querySelector('a[href*="/shorts"]')) {
                                    second.style.setProperty('display', 'none', 'important');
                                    second.setAttribute('data-antibrainrot-hidden', 'true');
                                }
                            }

                            // Shelves, carousels, and lockups
                            document.querySelectorAll('ytm-reel-shelf-renderer, ytd-reel-shelf-renderer, ytm-shorts-lockup-view-model, ytd-rich-shelf-renderer[is-shorts], [section-identifier="shorts"]').forEach(function(el) {
                                el.style.setProperty('display', 'none', 'important');
                                el.setAttribute('data-antibrainrot-hidden', 'true');
                                const parentSec = el.closest('ytm-item-section-renderer, ytm-rich-section-renderer, ytd-rich-section-renderer');
                                if (parentSec) {
                                    parentSec.style.setProperty('display', 'none', 'important');
                                    parentSec.setAttribute('data-antibrainrot-hidden', 'true');
                                }
                            });

                            // Any section with a header or heading titled "Shorts"
                            document.querySelectorAll('ytm-item-section-renderer, ytm-rich-section-renderer').forEach(function(sec) {
                                const header = sec.querySelector('h2, h3, .header, yt-formatted-string');
                                if (header && (header.textContent || '').trim().toLowerCase() === 'shorts') {
                                    sec.style.setProperty('display', 'none', 'important');
                                    sec.setAttribute('data-antibrainrot-hidden', 'true');
                                }
                            });
                        } else if (currentPlatform === 'facebook') {
                            // Facebook Reels navigation tabs and trays
                            document.querySelectorAll('a[href*="/reel/"], a[href*="/reels/"], a[href*="facebook.com/reel"], [data-pagelet*="Reels" i], [data-pagelet*="reels" i], [aria-label*="Reels" i], [aria-label*="reels" i], [data-sigil*="reels" i]').forEach(function(el) {
                                el.style.setProperty('display', 'none', 'important');
                                el.setAttribute('data-antibrainrot-hidden', 'true');
                                const parent = el.closest('[role="tab"], [role="listitem"], [data-pagelet], li');
                                if (parent && parent !== el) {
                                    parent.style.setProperty('display', 'none', 'important');
                                    parent.setAttribute('data-antibrainrot-hidden', 'true');
                                }
                            });

                            document.querySelectorAll('[role="tab"], div[data-sigil="tab"]').forEach(function(tab) {
                                if ((tab.textContent || '').trim().toLowerCase().indexOf('reel') !== -1) {
                                    tab.style.setProperty('display', 'none', 'important');
                                    tab.setAttribute('data-antibrainrot-hidden', 'true');
                                }
                            });
                        } else if (currentPlatform === 'snapchat') {
                            // Snapchat Spotlight icon and stories
                            document.querySelectorAll('a[href*="/spotlight"], a[href^="/spotlight"], button[aria-label*="Spotlight" i], [data-testid*="spotlight" i], [aria-label*="Spotlight" i]').forEach(function(el) {
                                el.style.setProperty('display', 'none', 'important');
                                el.setAttribute('data-antibrainrot-hidden', 'true');
                                const parent = el.closest('li, [role="listitem"], [role="tab"], div');
                                if (parent && parent !== el) {
                                    parent.style.setProperty('display', 'none', 'important');
                                    parent.setAttribute('data-antibrainrot-hidden', 'true');
                                }
                            });
                        } else if (currentPlatform === 'instagram') {
                            // Instagram Reels tab and explore cards
                            document.querySelectorAll('a[href*="/reels/"], svg[aria-label*="Reels" i], svg[aria-label*="reels" i], [data-page-type="reels"]').forEach(function(el) {
                                el.style.setProperty('display', 'none', 'important');
                                el.setAttribute('data-antibrainrot-hidden', 'true');
                                const parent = el.closest('div[role="listitem"], [role="tab"], li');
                                if (parent && parent !== el) {
                                    parent.style.setProperty('display', 'none', 'important');
                                    parent.setAttribute('data-antibrainrot-hidden', 'true');
                                }
                            });
                        } else if (currentPlatform === 'tiktok') {
                            // TikTok feeds and explore
                            document.querySelectorAll('[data-e2e="nav-foryou"], [data-e2e="nav-following"], [data-e2e="nav-live"], [data-e2e="nav-explore"], a[href*="/foryou"], a[href*="/live"], a[href*="/explore"]').forEach(function(el) {
                                el.style.setProperty('display', 'none', 'important');
                                el.setAttribute('data-antibrainrot-hidden', 'true');
                                const parent = el.closest('li, [role="listitem"], [role="tab"], div');
                                if (parent && parent !== el) {
                                    parent.style.setProperty('display', 'none', 'important');
                                    parent.setAttribute('data-antibrainrot-hidden', 'true');
                                }
                            });
                        }
                    } catch(platErr) {}

                    try {
                        window.__antiBrainrotHiddenCount = document.querySelectorAll('[data-antibrainrot-hidden="true"]').length;
                        if (window.AntiBrainrotBridge && typeof window.AntiBrainrotBridge.postMessage === 'function') {
                            window.AntiBrainrotBridge.postMessage(JSON.stringify({
                                type: 'hiddenCount',
                                count: window.__antiBrainrotHiddenCount
                            }));
                        }
                        console.log('[AntiBrainrotCount] ' + window.__antiBrainrotHiddenCount);
                    } catch(e) {}
                }

                // Instagram Single Reel Allowance & Next-Reel Blocking
                function triggerNextReelBlock(triggerSource) {
                    if (window.__antiBrainrotNextReelBlocked) return;
                    window.__antiBrainrotNextReelBlocked = true;
                    console.warn('[AntiBrainrot] Next Reel advance blocked (' + triggerSource + ')');

                    // Instantly pause, freeze & blank out all videos so next Reel content is NEVER visible
                    try {
                        document.querySelectorAll('video').forEach(function(v) {
                            try { v.pause(); v.style.setProperty('display', 'none', 'important'); v.src = ''; } catch(e) {}
                        });
                        document.documentElement.style.setProperty('overflow', 'hidden', 'important');
                        document.body.style.setProperty('overflow', 'hidden', 'important');
                    } catch(e) {}

                    // Notify native Android bridge
                    if (window.AntiBrainrotBridge && typeof window.AntiBrainrotBridge.postMessage === 'function') {
                        try {
                            window.AntiBrainrotBridge.postMessage(JSON.stringify({
                                type: 'blockedRoute',
                                feedName: 'Instagram Reels',
                                reason: 'next_reel'
                            }));
                        } catch(e) {}
                    }

                    // Fallback URL redirection
                    setTimeout(function() {
                        window.location.replace('https://antibrainrot.local/blocked?reason=next_reel&platform=instagram');
                    }, 50);
                }

                if ('${platformId.id}' === 'instagram' && !window.__antiBrainrotReelHandlerInstalled) {
                    window.__antiBrainrotReelHandlerInstalled = true;

                    // 1. Gesture detection: vertical swipe gestures (both upward and downward) ONLY on direct Reel viewing pages
                    // to prevent advancing to another Reel or moving the page
                    let touchStartY = 0;
                    let touchStartX = 0;
                    let touchStartTime = 0;

                    window.addEventListener('touchstart', function(e) {
                        if (!isDirectReelPage()) return;
                        if (e.touches && e.touches.length > 0) {
                            touchStartY = e.touches[0].clientY;
                            touchStartX = e.touches[0].clientX;
                            touchStartTime = Date.now();
                        }
                    }, { passive: true, capture: true });

                    window.addEventListener('touchmove', function(e) {
                        if (!isDirectReelPage()) return;
                        if (e.touches && e.touches.length > 0) {
                            const currentY = e.touches[0].clientY;
                            const currentX = e.touches[0].clientX;
                            const rawDeltaY = touchStartY - currentY;
                            const absDeltaY = Math.abs(rawDeltaY);
                            const deltaX = Math.abs(touchStartX - currentX);

                            // Intercept vertical swipes in both directions (upward advance or downward scroll)
                            // 25px displacement with vertical dominance catches normal swipes and early flings
                            if (absDeltaY > 25 && absDeltaY > deltaX * 1.2) {
                                if (e.cancelable) e.preventDefault();
                                e.stopPropagation();
                                triggerNextReelBlock(rawDeltaY > 0 ? 'swipe_up_detected' : 'swipe_down_detected');
                            }
                        }
                    }, { passive: false, capture: true });

                    // Fast fling detection on touchend
                    window.addEventListener('touchend', function(e) {
                        if (!isDirectReelPage()) return;
                        if (e.changedTouches && e.changedTouches.length > 0) {
                            const endY = e.changedTouches[0].clientY;
                            const endX = e.changedTouches[0].clientX;
                            const rawDeltaY = touchStartY - endY;
                            const absDeltaY = Math.abs(rawDeltaY);
                            const deltaX = Math.abs(touchStartX - endX);
                            const elapsed = Math.max(1, Date.now() - touchStartTime);
                            const velocityY = absDeltaY / elapsed; // px per ms

                            // Catch fast flings: high velocity (>0.30 px/ms with vertical bias) or displacement >25px
                            if ((absDeltaY > 25 && absDeltaY > deltaX * 1.2) || (velocityY > 0.30 && absDeltaY > deltaX)) {
                                triggerNextReelBlock(rawDeltaY > 0 ? 'fling_up_detected' : 'fling_down_detected');
                            }
                        }
                    }, { passive: true, capture: true });

                    // 2. Mouse wheel / trackpad scroll in BOTH directions ONLY on direct Reel viewing pages
                    window.addEventListener('wheel', function(e) {
                        if (!isDirectReelPage()) return;
                        if (Math.abs(e.deltaY) > 15) {
                            if (e.cancelable) e.preventDefault();
                            e.stopPropagation();
                            triggerNextReelBlock(e.deltaY > 0 ? 'wheel_scroll_down_detected' : 'wheel_scroll_up_detected');
                        }
                    }, { passive: false, capture: true });

                    // 3. Keyboard navigation (Arrow keys, Page Up/Down, Space)
                    window.addEventListener('keydown', function(e) {
                        if (!isDirectReelPage()) return;
                        const key = e.key || e.code;
                        if (['ArrowDown', 'ArrowUp', 'PageDown', 'PageUp', ' ', 'Space'].indexOf(key) !== -1) {
                            const target = e.target;
                            const isInput = target && (target.tagName === 'INPUT' || target.tagName === 'TEXTAREA' || target.isContentEditable);
                            if (!isInput) {
                                if (e.cancelable) e.preventDefault();
                                e.stopPropagation();
                                triggerNextReelBlock('key_scroll_detected_' + key);
                            }
                        }
                    }, { passive: false, capture: true });

                    // 4. Viewport scroll change safety net
                    let lastScrollY = window.scrollY || window.pageYOffset || 0;
                    window.addEventListener('scroll', function() {
                        if (!isDirectReelPage()) return;
                        const currentScrollY = window.scrollY || window.pageYOffset || 0;
                        if (Math.abs(currentScrollY - lastScrollY) > 15) {
                            triggerNextReelBlock('window_scroll_detected');
                        }
                    }, { passive: true, capture: true });
                }

                // Apply initial sweep
                applyDomFilter();

                // 4. MutationObserver for dynamically inserted elements
                window.__antiBrainrotObserver = new MutationObserver(function(mutations) {
                    if (filterDebounceTimeout) clearTimeout(filterDebounceTimeout);
                    filterDebounceTimeout = setTimeout(applyDomFilter, 80);
                });

                if (document.body) {
                    window.__antiBrainrotObserver.observe(document.body, {
                        childList: true,
                        subtree: true
                    });
                } else {
                    document.addEventListener('DOMContentLoaded', function() {
                        if (document.body && window.__antiBrainrotObserver) {
                            window.__antiBrainrotObserver.observe(document.body, {
                                childList: true,
                                subtree: true
                            });
                        }
                    });
                }

                window.__antiBrainrotDiagnostics = function() {
                    return JSON.stringify({
                        platform: '${platformId.id}',
                        installed: true,
                        hiddenElements: window.__antiBrainrotHiddenCount || 0,
                        url: window.location.href
                    });
                };

                console.log('[AntiBrainrot] Filtering active for ${platformId.id}');
            })();
        """.trimIndent()
    }
}
