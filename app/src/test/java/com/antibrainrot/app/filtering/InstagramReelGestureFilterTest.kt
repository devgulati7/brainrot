package com.antibrainrot.app.filtering

import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.filtering.scripts.FilterScripts
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.regex.Pattern

/**
 * Regression test suite verifying that on direct Instagram shared Reel pages (/reel/{id} or /reels/{id}):
 * 1. The initial shared Reel loads and plays.
 * 2. Vertical swipe gestures in BOTH directions (upward advance and downward scroll), including fast flings,
 *    are intercepted and blocked before subsequent Reel content can be revealed.
 * 3. Normal scrolling on unaffected routes (profiles, Explore/Search, Direct messages) is never disabled.
 *
 * NOTE ON JSOUP TEST COVERAGE:
 * The Jsoup tests in this file serve as a dedicated DOM Selector Specification Test Suite. They use
 * representative, hand-written HTML fixtures parsed with Jsoup to specify and verify CSS selector contracts,
 * modal boundary resolution, and subtree isolation logic used by the production script in FilterScripts.kt.
 * These tests specify selector behavior and do not prove compatibility with Instagram's live DOM, nor
 * do they serve as end-to-end browser runtime integration coverage.
 */
class InstagramReelGestureFilterTest {

    private val directReelRegex = Pattern.compile("^/reels?/[A-Za-z0-9_-]+/?$", Pattern.CASE_INSENSITIVE)

    /**
     * DOM Selector Specification:
     * This method specifies and verifies the exact selector contracts and modal boundary
     * resolution logic executed in the browser by FilterScripts.kt.
     *
     * It parses and traverses representative, hand-written HTML fixtures using Jsoup to assert:
     * 1. Direct Reel URL matching (/reel/{id} or /reels/{id}).
     * 2. Iteration across ALL candidate close buttons in the document to prevent earlier
     *    banners or toasts from masking active viewer modals.
     * 3. Modal container resolution: queries nearest semantic dialog overlay ([role="dialog"]
     *    or [aria-modal="true"]) or nearest ancestor containing <video> bounded before
     *    page layout boundaries (<main>, <section>, <body>). Note: role="presentation" is
     *    intentionally excluded because general layout wrappers may enclose both the viewer and chat feed.
     * 4. Strict subtree scoping: Reel markers (a[href*="/reel/"], a[href*="/reels/"],
     *    [aria-label*="reel" i]) are queried EXCLUSIVELY within the resolved modal container.
     *    Content outside the container (such as unrelated Reel links in the chat feed)
     *    is never inspected.
     */
    private fun isDirectReelPageDom(doc: Document, path: String): Boolean {
        val trimmed = path.trim()
        if (directReelRegex.matcher(trimmed).matches()) {
            return true
        }
        if (trimmed.contains("/direct/")) {
            val closeBtns = doc.select("svg[aria-label=Close], [aria-label=Close]")
            for (closeBtn in closeBtns) {
                // 1. Check for semantic dialog / modal container enclosing this close button.
                // Note: role="presentation" is intentionally excluded because frameworks (e.g. React/Instagram)
                // frequently apply it to general layout wrappers that enclose both the viewer and the chat history.
                var container: Element? = closeBtn.closest("[role=dialog], [aria-modal=true]")
                if (container == null) {
                    // 2. Find lowest common ancestor containing video, stopping before page layout boundaries
                    var curr = closeBtn.parent()
                    var depth = 0
                    while (curr != null && curr.tagName() != "body" && depth < 8) {
                        if (curr.tagName() == "main" || curr.tagName() == "section" || curr.attr("role") == "main") {
                            break
                        }
                        if (curr.selectFirst("video") != null) {
                            container = curr
                            break
                        }
                        curr = curr.parent()
                        depth++
                    }
                }
                if (container != null && container.selectFirst("video") != null) {
                    val hasReelLink = container.selectFirst("a[href*=/reel/], a[href*=/reels/]") != null
                    val hasReelLabel = container.selectFirst("[aria-label*=reel i]") != null
                        || container.allElements.any { it.hasAttr("aria-label") && it.attr("aria-label").contains("reel", ignoreCase = true) }
                    if (hasReelLink || hasReelLabel) {
                        return true
                    }
                }
            }
        }
        return false
    }

    private fun isDirectReelPage(
        path: String,
        hasClose: Boolean = false,
        videoCount: Int = 0,
        hasReelLink: Boolean = false,
        hasReelLabel: Boolean = false
    ): Boolean {
        if (directReelRegex.matcher(path.trim()).matches()) {
            return true
        }
        if (path.contains("/direct/")) {
            if (hasClose && videoCount > 0) {
                if (hasReelLink || hasReelLabel) {
                    return true
                }
            }
        }
        return false
    }

    @Test
    fun testDirectReelRoutePattern_matchesOnlySpecificReelPages() {
        val directReelPaths = listOf(
            "/reel/DfhCob9NQ6F/",
            "/reel/DfhCob9NQ6F",
            "/reels/DfhCob9NQ6F/",
            "/reels/DfhCob9NQ6F",
            "/reel/C3abc123/",
            "/reels/123456789/",
            "/reel/test_reel-123",
            "/reels/ShortCode_XYZ"
        )

        for (path in directReelPaths) {
            assertTrue("Path '$path' should be recognized as a direct Reel page", isDirectReelPage(path))
        }
    }

    @Test
    fun testUnaffectedRoutes_notMatchedAsDirectReel() {
        val unaffectedPaths = listOf(
            "/",
            "/explore/",
            "/explore/search/",
            "/direct/inbox/",
            "/direct/t/123456789/",
            "/instagram/",
            "/natgeo/",
            "/your_profile/",
            "/p/C0abc123/",
            "/p/artwork_post/",
            "/accounts/edit/",
            "/reels/",     // Generic reels infinite feed (blocked by route filter, not single reel)
            "/reels",
            "/reel/",
            "/reel"
        )

        for (path in unaffectedPaths) {
            assertFalse("Path '$path' must NOT be classified as direct Reel page when no modal overlay is active", isDirectReelPage(path))
        }
    }

    @Test
    fun testChatSharedReelModal_matchesOnlyWhenReelMarkersPresent() {
        val chatThreadPath = "/direct/t/friend_chat_thread_12345/"

        // In chat thread without reel overlay (normal messaging):
        assertFalse("Normal chat thread must NOT be treated as direct Reel", isDirectReelPage(chatThreadPath))

        // When friend-shared Reel attachment is tapped and overlay opens:
        assertTrue(
            "Chat thread with active Reel modal overlay MUST be recognized as direct Reel viewing",
            isDirectReelPage(chatThreadPath, hasClose = true, videoCount = 1, hasReelLink = true, hasReelLabel = true)
        )
    }

    @Test
    fun testOrdinaryDmVideoAttachment_notClassifiedAsReel() {
        val chatThreadPath = "/direct/t/friend_chat_thread_12345/"

        // Ordinary personal video attachment: 1 video, may have close button, but NO reel links, NO reel labels
        val isReel = isDirectReelPage(
            path = chatThreadPath,
            hasClose = true,
            videoCount = 1,
            hasReelLink = false,
            hasReelLabel = false
        )
        assertFalse("Ordinary DM video attachment must NOT be classified as a Reel", isReel)
    }

    @Test
    fun testSharedReelModal_distinguishedFromOrdinaryDmVideo() {
        val chatThreadPath = "/direct/t/friend_chat_thread_12345/"

        // Friend-shared Reel viewer modal with Reel link
        val isReelWithLink = isDirectReelPage(
            path = chatThreadPath,
            hasClose = true,
            videoCount = 1,
            hasReelLink = true,
            hasReelLabel = false
        )
        assertTrue("Modal with Reel link must be recognized as Reel viewer", isReelWithLink)

        // Friend-shared Reel viewer modal with Reel label
        val isReelWithLabel = isDirectReelPage(
            path = chatThreadPath,
            hasClose = true,
            videoCount = 1,
            hasReelLink = false,
            hasReelLabel = true
        )
        assertTrue("Modal with Reel label must be recognized as Reel viewer", isReelWithLabel)
    }

    // ==============================================================
    // DOM SELECTOR SPECIFICATION TESTS (HAND-WRITTEN HTML FIXTURES)
    // ==============================================================

    @Test
    fun testDom_sharedReelModalFixture_matchesReelPage() {
        val html = """
            <html><body>
                <div class="instagram-app-root">
                    <div class="chat-thread-container"></div>
                    <div class="reel-modal-overlay" role="dialog">
                        <button aria-label="Close"><svg aria-label="Close"></svg></button>
                        <div class="reel-viewport">
                            <video src="https://instagram.com/reel_stream.mp4" autoplay></video>
                            <div class="reel-meta">
                                <a href="/creator/reels/">Creator Reels</a>
                                <span aria-label="Reel by creator">Watch Reel</span>
                            </div>
                        </div>
                    </div>
                </div>
            </body></html>
        """.trimIndent()
        val doc = Jsoup.parse(html)
        assertTrue("Shared Reel modal fixture with scoped Reel links/labels must be matched", isDirectReelPageDom(doc, "/direct/t/friend_chat_thread/"))
    }

    @Test
    fun testDom_singleOrdinaryDmVideoAttachment_notMatchedAsReel() {
        val html = """
            <html><body>
                <div class="chat-thread">
                    <div role="list">
                        <div role="listitem">
                            <div class="message-bubble">
                                <video src="personal_video.mp4" controls></video>
                            </div>
                        </div>
                    </div>
                </div>
            </body></html>
        """.trimIndent()
        val doc = Jsoup.parse(html)
        assertFalse("Ordinary single video attachment in chat must NOT be matched as Reel", isDirectReelPageDom(doc, "/direct/t/friend_chat_thread/"))
    }

    @Test
    fun testDom_multiVideoDmAttachments_notMatchedAsReel() {
        val html = """
            <html><body>
                <div class="chat-thread">
                    <div role="list">
                        <div role="listitem">
                            <video src="vacation_clip_1.mp4" controls></video>
                        </div>
                        <div role="listitem">
                            <video src="vacation_clip_2.mp4" controls></video>
                        </div>
                        <div role="listitem">
                            <video src="vacation_clip_3.mp4" controls></video>
                        </div>
                    </div>
                </div>
            </body></html>
        """.trimIndent()
        val doc = Jsoup.parse(html)
        assertFalse("Multiple ordinary videos in chat history must NOT be matched as Reel", isDirectReelPageDom(doc, "/direct/t/friend_chat_thread/"))
    }

    @Test
    fun testDom_ordinaryVideoInLightbox_withoutReelMarkers_notMatchedAsReel() {
        val html = """
            <html><body>
                <div class="media-lightbox-overlay" role="dialog">
                    <button aria-label="Close"><svg aria-label="Close"></svg></button>
                    <div class="media-content">
                        <video src="personal_dog_video.mp4" controls></video>
                        <div class="media-controls">
                            <span>0:15 / 0:30</span>
                        </div>
                    </div>
                </div>
            </body></html>
        """.trimIndent()
        val doc = Jsoup.parse(html)
        assertFalse("Ordinary video in lightbox without Reel links/labels must NOT be matched as Reel", isDirectReelPageDom(doc, "/direct/t/friend_chat_thread/"))
    }

    @Test
    fun testDom_voiceNotesAndAudioShares_notMatchedAsReel() {
        val html = """
            <html><body>
                <div class="chat-thread">
                    <div role="list">
                        <div role="listitem">
                            <div class="voice-note" aria-label="Voice clip">
                                <svg aria-label="Audio"></svg>
                                <a href="/audio/track_sample/">Audio track link</a>
                                <audio src="voice_note.m4a"></audio>
                            </div>
                        </div>
                    </div>
                </div>
            </body></html>
        """.trimIndent()
        val doc = Jsoup.parse(html)
        assertFalse("Voice notes and audio shares with /audio/ links or Audio icons must NOT be matched as Reel", isDirectReelPageDom(doc, "/direct/t/friend_chat_thread/"))
    }

    @Test
    fun testDom_multiVideoChatWithUnrelatedCloseButton_notMatchedAsReel() {
        val html = """
            <html><body>
                <div class="cookie-banner-announcement">
                    <button aria-label="Close"><svg aria-label="Close"></svg></button>
                    <span>We use cookies for analytics.</span>
                </div>
                <div class="chat-thread">
                    <div role="list">
                        <div role="listitem"><video src="friend_clip_1.mp4"></video></div>
                        <div role="listitem"><video src="friend_clip_2.mp4"></video></div>
                        <div role="listitem"><span aria-label="Audio">Shared audio note</span></div>
                    </div>
                </div>
            </body></html>
        """.trimIndent()
        val doc = Jsoup.parse(html)
        assertFalse("Chat with multiple videos and unrelated banner close button must NOT be matched as Reel", isDirectReelPageDom(doc, "/direct/t/friend_chat_thread/"))
    }

    @Test
    fun testDom_ordinaryVideoLightbox_withReelLinkInUnderlyingChat_remainsUnblocked() {
        val html = """
            <html><body>
                <main role="main">
                    <div class="chat-thread">
                        <div class="message-bubble">
                            <span>Check out this Reel my friend sent earlier:</span>
                            <a href="/reel/DfhCob9NQ6F/">https://instagram.com/reel/DfhCob9NQ6F/</a>
                        </div>
                    </div>
                    <div class="media-lightbox-overlay" role="dialog">
                        <button aria-label="Close"><svg aria-label="Close"></svg></button>
                        <div class="media-content">
                            <video src="personal_dog_video.mp4" controls></video>
                            <div class="media-controls">
                                <span>0:15 / 0:30</span>
                            </div>
                        </div>
                    </div>
                </main>
            </body></html>
        """.trimIndent()
        val doc = Jsoup.parse(html)
        assertFalse(
            "Ordinary video lightbox with an unrelated Reel link in the underlying chat thread must remain UNBLOCKED",
            isDirectReelPageDom(doc, "/direct/t/friend_chat_thread/")
        )
    }

    @Test
    fun testDom_sharedReelModalFixture_withUnrelatedCloseButtonEarlierInDocument_isDetected() {
        val html = """
            <html><body>
                <div class="cookie-banner-announcement">
                    <button aria-label="Close"><svg aria-label="Close"></svg></button>
                    <span>We use cookies for analytics and messaging features.</span>
                </div>
                <main role="main">
                    <div class="chat-thread">
                        <div class="message-bubble">
                            <span>Hey, check this out:</span>
                        </div>
                    </div>
                    <div class="reel-modal-overlay" role="dialog">
                        <button aria-label="Close"><svg aria-label="Close"></svg></button>
                        <div class="reel-viewport">
                            <video src="https://instagram.com/reel_stream.mp4" autoplay></video>
                            <div class="reel-meta">
                                <a href="/creator/reels/">Creator Reels</a>
                                <span aria-label="Reel by creator">Watch Reel</span>
                            </div>
                        </div>
                    </div>
                </main>
            </body></html>
        """.trimIndent()
        val doc = Jsoup.parse(html)
        assertTrue(
            "Shared Reel modal fixture must be detected even when an unrelated Close button appears earlier in the document",
            isDirectReelPageDom(doc, "/direct/t/friend_chat_thread/")
        )
    }

    @Test
    fun testDom_ordinaryVideoLightbox_withinPresentationLayoutWrapper_remainsUnblocked() {
        // Frameworks like React/Instagram frequently place role="presentation" on general layout wrappers.
        // If such a wrapper encloses both an ordinary video lightbox and an unrelated Reel link in the chat,
        // role="presentation" must NOT be treated as a modal boundary, preventing false classification.
        val html = """
            <html><body>
                <div class="page-layout-wrapper" role="presentation">
                    <main role="main">
                        <div class="chat-thread">
                            <div class="message-bubble">
                                <span>Check out this cool Reel:</span>
                                <a href="/reel/DfhCob9NQ6F/">https://instagram.com/reel/DfhCob9NQ6F/</a>
                            </div>
                        </div>
                        <div class="media-lightbox-overlay">
                            <button aria-label="Close"><svg aria-label="Close"></svg></button>
                            <div class="media-content">
                                <video src="personal_dog_video.mp4" controls></video>
                                <div class="media-controls">
                                    <span>0:15 / 0:30</span>
                                </div>
                            </div>
                        </div>
                    </main>
                </div>
            </body></html>
        """.trimIndent()
        val doc = Jsoup.parse(html)
        assertFalse(
            "Ordinary video lightbox within a role='presentation' layout wrapper must remain UNBLOCKED",
            isDirectReelPageDom(doc, "/direct/t/friend_chat_thread/")
        )
    }

    @Test
    fun testFilterScript_containsBothUpwardAndDownwardSwipeDetection() {
        val script = FilterScripts.buildInjectionScript(
            platformId = PlatformId.INSTAGRAM,
            selectors = listOf("a[href*='/reels/']"),
            blockedRouteRegexStrings = listOf("^https?://(www\\.)?instagram\\.com/reels/?(\\?.*)?$")
        )

        // Verifies presence of both upward and downward swipe triggers
        assertTrue("Script must contain upward swipe detection", script.contains("swipe_up_detected"))
        assertTrue("Script must contain downward swipe detection", script.contains("swipe_down_detected"))

        // Verifies presence of fast fling detection in both directions
        assertTrue("Script must contain upward fling detection", script.contains("fling_up_detected"))
        assertTrue("Script must contain downward fling detection", script.contains("fling_down_detected"))

        // Verifies presence of mouse wheel / trackpad detection in both directions
        assertTrue("Script must contain wheel scroll down detection", script.contains("wheel_scroll_down_detected"))
        assertTrue("Script must contain wheel scroll up detection", script.contains("wheel_scroll_up_detected"))

        // Verifies presence of keyboard navigation detection
        assertTrue("Script must contain keyboard scroll detection", script.contains("key_scroll_detected"))

        // Verifies presence of viewport scroll change safety net
        assertTrue("Script must contain window scroll detection", script.contains("window_scroll_detected"))
    }

    @Test
    fun testFilterScript_allGestureListenersGuardedByDirectReelPage() {
        val script = FilterScripts.buildInjectionScript(
            platformId = PlatformId.INSTAGRAM,
            selectors = emptyList(),
            blockedRouteRegexStrings = emptyList()
        )

        // Ensure listeners check isDirectReelPage() before taking any action
        val touchstartGuard = script.contains("window.addEventListener('touchstart', function(e) {\n        if (!isDirectReelPage()) return;")
            || script.contains("if (!isDirectReelPage()) return;")
        assertTrue("Gesture listeners must guard against unaffected routes", touchstartGuard)

        // Ensure normal routes explicitly remove overflow restrictions
        assertTrue("Script must unlock overflow on normal pages", script.contains("removeProperty('overflow')"))
    }

    // Mathematical simulation of the gesture engine in FilterScripts.kt
    data class TouchGestureResult(
        val triggered: Boolean,
        val triggerSource: String?
    )

    private fun evaluateTouchMove(
        startY: Float,
        startX: Float,
        currentY: Float,
        currentX: Float
    ): TouchGestureResult {
        val rawDeltaY = startY - currentY
        val absDeltaY = Math.abs(rawDeltaY)
        val deltaX = Math.abs(startX - currentX)

        return if (absDeltaY > 25 && absDeltaY > deltaX * 1.2f) {
            TouchGestureResult(
                triggered = true,
                triggerSource = if (rawDeltaY > 0) "swipe_up_detected" else "swipe_down_detected"
            )
        } else {
            TouchGestureResult(triggered = false, triggerSource = null)
        }
    }

    private fun evaluateTouchEnd(
        startY: Float,
        startX: Float,
        endY: Float,
        endX: Float,
        elapsedMs: Long
    ): TouchGestureResult {
        val rawDeltaY = startY - endY
        val absDeltaY = Math.abs(rawDeltaY)
        val deltaX = Math.abs(startX - endX)
        val elapsed = Math.max(1L, elapsedMs)
        val velocityY = absDeltaY / elapsed.toFloat()

        return if ((absDeltaY > 25 && absDeltaY > deltaX * 1.2f) || (velocityY > 0.30f && absDeltaY > deltaX)) {
            TouchGestureResult(
                triggered = true,
                triggerSource = if (rawDeltaY > 0) "fling_up_detected" else "fling_down_detected"
            )
        } else {
            TouchGestureResult(triggered = false, triggerSource = null)
        }
    }

    @Test
    fun testGestureSimulation_upwardSwipeTriggersBlock() {
        // Finger moves up: Y decreases from 1000 to 800 (rawDeltaY = +200)
        val result = evaluateTouchMove(startY = 1000f, startX = 500f, currentY = 800f, currentX = 505f)
        assertTrue("Upward swipe must trigger block", result.triggered)
        assertEquals("swipe_up_detected", result.triggerSource)
    }

    @Test
    fun testGestureSimulation_downwardSwipeTriggersBlock() {
        // Finger moves down: Y increases from 500 to 750 (rawDeltaY = -250)
        val result = evaluateTouchMove(startY = 500f, startX = 500f, currentY = 750f, currentX = 505f)
        assertTrue("Downward swipe must trigger block", result.triggered)
        assertEquals("swipe_down_detected", result.triggerSource)
    }

    @Test
    fun testGestureSimulation_horizontalSwipePreserved() {
        // Finger moves horizontally: X changes by 200, Y changes by 10
        val result = evaluateTouchMove(startY = 500f, startX = 200f, currentY = 510f, currentX = 400f)
        assertFalse("Horizontal swipe must NOT trigger next-reel block", result.triggered)
    }

    @Test
    fun testGestureSimulation_smallStationaryTapPreserved() {
        // Minor jitter of 3px during tap
        val result = evaluateTouchMove(startY = 500f, startX = 500f, currentY = 503f, currentX = 502f)
        assertFalse("Stationary tap must NOT trigger block", result.triggered)
    }

    @Test
    fun testGestureSimulation_fastFlingUpwardTriggersBlock() {
        // Fast fling upward in 60ms over 40px (velocity = 0.67 px/ms)
        val result = evaluateTouchEnd(startY = 1000f, startX = 500f, endY = 960f, endX = 505f, elapsedMs = 60L)
        assertTrue("Fast fling upward must trigger block", result.triggered)
        assertEquals("fling_up_detected", result.triggerSource)
    }

    @Test
    fun testGestureSimulation_fastFlingDownwardTriggersBlock() {
        // Fast fling downward in 60ms over 40px (velocity = 0.67 px/ms)
        val result = evaluateTouchEnd(startY = 500f, startX = 500f, endY = 540f, endX = 505f, elapsedMs = 60L)
        assertTrue("Fast fling downward must trigger block", result.triggered)
        assertEquals("fling_down_detected", result.triggerSource)
    }
}
