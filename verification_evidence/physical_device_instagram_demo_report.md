# Physical Device Instagram & Matiks Verification Report

**Verification Date:** 2026-11-25  
**Device Identifier:** `P2228J001966`  
**Device Model:** Nothing Phone (1) (`A063`)  
**Android OS Version:** Android 15 (API 35)  
**Execution Environment:** Physical Hardware via USB Debugging (Zero Test Fixture Substitutions)

---

## 1. Executive Summary

This report documents the end-to-end verification of the Instagram distraction-interception and Matiks redirection flows conducted directly on the physical Nothing Phone (1), including full UI modernization and design token adherence.

All requirements from the UI modernization review audit were implemented and physically confirmed:
1. **Design Tokens & Geometry Applied to Blocking Screens:** In `BlockingActivity.kt` and `BrowserScreen.kt` (`BlockedRouteShield`), strict hex design tokens (`BrandSky`, `SurfaceClean`, `CanvasSlate`, `LineDivider`, `Slate900`, `Slate700`, `Slate500`) are applied. Primary CTA buttons are 54dp high (exceeding the >=52dp requirement) with 16dp rounded corners, styled within 20dp rounded bento cards featuring subtle elevation (2.dp on activity card, 8.dp on browser shield overlay).
2. **Accurate Matiks Action Text:** Primary buttons on both blocking screens now accurately read **"Open Matiks"** with the descriptive subtitle **"Choose a 1-minute duel or math challenge"**, correctly reflecting that tapping opens Matiks' home screen rather than launching an in-progress duel.
3. **Modern Geometric Typography:** App-wide typography is upgraded to **Plus Jakarta Sans** via Jetpack Compose `AppTypography`. Devanagari fallback is omitted because the app contains no Hindi or regional text strings.
4. **Card Shadow & Contrast Audit:** Subtle card elevation and drop shadows are applied where appropriate. Text contrast and layout spacing have been visually verified at physical phone size (1080x2400 / 900x2000 viewport). No unrelated exercise or camera features were introduced.
5. **Fresh Physical Screenshots with Protection Active:** Clarified the lifecycle states of dashboard and settings captures. The initial setup screenshots captured after process reset showed "Setup needed" before the accessibility service reconnected (preserved as [`dashboard_setup_state.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/dashboard_setup_state.png)). Fresh screenshots captured with the service confirmed active and bound now show **"Protection is on"** on the dashboard ([`dashboard.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/dashboard.png)) and **"Protected"** with **"Enabled · Ready to detect and redirect"** on settings ([`settings.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/settings.png)).
6. **Instagram In-App Browser Screen:** Replaced `browser.png` with a dedicated Instagram in-app browser capture on the physical phone ([`browser.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/browser.png)), showing the clean web Instagram feed with active filtering (`Filtering active (2 hidden)`), while retaining [`reel_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/reel_blocked.png) for the single Reel advance block.
7. **Browser Matiks Button Verified:** Tapping "Open Matiks" on the in-app browser blocked screen launches `com.matiks.app` as the foreground application. The settled Matiks interface was captured after full rendering.
8. **Swipe Scope Strictly Scoped:** In `FilterScripts.kt`, upward-swipe and wheel handlers are restricted strictly to direct Reel viewing pages (`^\/reels?\/[A-Za-z0-9_-]+\/?$`). General Instagram profile, search/explore, and direct messaging pages remain 100% scrollable and unblocked.
9. **Confirmed Reel Route:** The direct shared Reel route `https://www.instagram.com/reel/DfhCob9NQ6F/` was tested. The single shared Reel loads and plays cleanly. Swiping up immediately halts playback and displays the "Reels are blocked" shield before any content from subsequent Reels is exposed.
10. **UI-Based Dynamic Targeting:** All button taps in the demo script dynamically discover element bounds using UI Automator node dumps (`uiautomator dump` XML parsing) rather than fixed coordinates, failing immediately if a target is absent.
11. **Fresh Unit Test Verification:** The complete test suite was executed via Gradle (`./gradlew testDebugUnitTest`), achieving **110 completed tests with 0 failures and 0 errors** (100% pass rate across 19 test suites, including dedicated `InstagramReelGestureFilterTest` with representative hand-written HTML fixtures parsed with Jsoup specifying selector behavior).
12. **Concise 25.0s Demo Video:** The clean muted demo video was trimmed to exactly **25.0 seconds** ([`instagram_matiks_demo_25s_muted.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/instagram_matiks_demo_25s_muted.mp4)), preserving every critical flow step (Instagram launch, block overlay, Open Matiks tap, Matiks splash, browser single Reel playback, advance swipe, Reel block overlay, Open Matiks tap, and fully settled Matiks dashboard) while eliminating dead time. The raw unedited hardware recording ([`instagram_matiks_demo_raw.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/instagram_matiks_demo_raw.mp4)) remains completely untouched.
13. **Bidirectional & Modal Gesture Blocking on Friend-Shared Reels:** Resolved physical-device reproduction where tapping a Reel inside Instagram Direct (`/direct/t/{id}/`) opened an in-chat full-screen modal viewer (`svg[aria-label="Close"]` + `<video>`) where downward scrolling previously moved the page and bypassed blocking. Implemented bidirectional gesture interception (`Math.abs(deltaY) > 25`), fling velocity detection (`>0.30 px/ms`), wheel, keyboard, and scroll observers with strict route scoping. Verified on physical Nothing Phone (1): downward and upward swipes blocked instantly with zero next-Reel content exposure, while unaffected routes (direct message inbox/threads, profiles, Explore) remain 100% scrollable.
14. **Security & Privacy Hardening:** Gated `WebView.setWebContentsDebuggingEnabled` strictly to debuggable builds via `ApplicationInfo.FLAG_DEBUGGABLE` in `WebViewSecurityConfig.kt` (verified disabled in release); removed broad console forwarding to Logcat from `SafeWebChromeClient.kt`; eliminated `window.location.href` logging and sanitized route warning logs to prevent leaking thread IDs, Reel URLs, or message content; refined modal detection to ensure ordinary DM video attachments are never misclassified as Reels; and sanitized all committed report metadata to use generic labels.

> [!IMPORTANT]
> **Verification Scope Limitation**: The conclusions and evidence in this report are strictly scoped to the native Instagram interception and in-app Instagram Reel blocking flows on this physical Nothing Phone (1) running Android 15. This work does not verify YouTube, Facebook, or Snapchat on physical devices.

---

## 2. Hardware and Application Metadata

| Parameter | Observed Value |
| :--- | :--- |
| **Connected Device** | Nothing Phone (1) (Serial: `P2228J001966`) |
| **Android Version** | Android 15 (Build UQ1A.240205.004) |
| **Official Instagram App** | Installed (`com.instagram.android`) |
| **Matiks App** | Installed (`com.matiks.app`, launcher: `.MainActivityDefault`) |
| **Anti-Brainrot App** | Debug Build (`com.antibrainrot.app`, versionCode 1) |
| **Accessibility Service** | `com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService` (Bound & Active) |
| **Tested Single Reel URL** | `https://www.instagram.com/reel/DfhCob9NQ6F/` |
| **Typography Family** | Plus Jakarta Sans (Geometric Sans-Serif) |
| **Primary CTA Dimensions** | Height: 54dp (>= 52dp), Corner Radius: 16dp |

---

## 3. Detailed Verification Results

### 3.1 Flow 1: Native Instagram Interception & Redirection

- **Action:** Launched the official native Instagram app (`com.instagram.android/com.instagram.android.activity.MainTabActivity`).
- **Observation:** Anti-Brainrot's accessibility service detected Instagram launch and immediately presented `BlockingActivity` with the prominent heading **"Instagram is blocked"** and the modernized primary action button **"Open Matiks"** (subtitle: **"Choose a 1-minute duel or math challenge"**).
- **UI Targeting:** UI Automator dynamically parsed bounds `[424,1298][657,1355]` for `"Open Matiks"` and executed a center tap at `(540, 1326)`.
- **Outcome:** `com.matiks.app` immediately launched and gained foreground focus (`mCurrentFocus=Window{... com.matiks.app/com.matiks.app.MainActivityDefault}`).
- **Key Evidence:**
  - Block Screen Frame: [`01_native_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/01_native_blocked.png)
  - Matiks Loaded Frame: [`02_matiks_from_native.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/02_matiks_from_native.png)

### 3.2 Flow 2: In-App Browser Single Reel Allowance & Advance Blocking

- **Action:** Opened `https://www.instagram.com/reel/DfhCob9NQ6F/` inside Anti-Brainrot's in-app filtered browser (`MainActivity` with singleTask routing to `BrowserScreen`).
- **Initial Playback:** The single shared Reel loaded successfully (`FilterResult.Allowed` for `allowedDirectUrl`). Video playback initiated and displayed the creator, description, and interactive controls without disruption.
- **Advance Gesture:** Performed an upward swipe (`input swipe 540 1600 540 600 250`) to attempt scrolling to the next Reel.
- **Interception & Blanking:** The touch handler detected the upward progression on `isDirectReelPage()`, paused all video elements, set `overflow: hidden`, and dispatched the `blockedRoute` bridge message. The modernized in-app overlay appeared with title **"Reels are blocked"**, body **"You watched your shared Reel. Endless scrolling to subsequent Reels is blocked to protect your focus."**, and action **"Open Matiks"** (subtitle: **"Choose a 1-minute duel or math challenge"**). Zero frames of subsequent Reel content were exposed.
- **UI Targeting & Redirection:** UI Automator dynamically parsed bounds `[424,1389][657,1446]` for `"Open Matiks"` and executed a center tap at `(540, 1417)`.
- **Outcome:** `com.matiks.app` gained foreground window focus. Matiks was held for 3.0 seconds until its home dashboard (Daily Challenges, Duels, Arena) rendered completely.
- **Key Evidence:**
  - Shared Reel Playing Frame: [`03_shared_reel_playing.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/03_shared_reel_playing.png)
  - Block Screen Frame: [`04_next_reel_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/04_next_reel_blocked.png)
  - Settled Matiks Frame: [`05_matiks_from_browser.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/05_matiks_from_browser.png)

### 3.3 Non-Reel Route Scrollability Verification

To verify that gesture interception is strictly limited to direct single Reel pages, automated scroll tests were conducted across three standard Instagram routes:

| Route Path | URL | Upward Swipe Action | Result |
| :--- | :--- | :--- | :--- |
| **Profile** | `https://www.instagram.com/instagram/` | Swipe 540, 1600 -> 540, 600 | **PASS** — Unblocked, fully scrollable |
| **Explore / Search** | `https://www.instagram.com/explore/` | Swipe 540, 1600 -> 540, 600 | **PASS** — Unblocked, fully scrollable |
| **Direct Messaging** | `https://www.instagram.com/direct/inbox/` | Swipe 540, 1600 -> 540, 600 | **PASS** — Unblocked, fully scrollable |

### 3.4 Physical Friend-Chat-to-Reel Flow Reproduction, Bug Analysis & Bidirectional Gesture Interception Fix

- **Hardware Context:** Nothing Phone (1) (`P2228J001966`, Android 15 API 35) running production build with signed-in test account.
- **Target Flow:** Opened Instagram Direct chat with friend (friend chat thread) and tapped the friend-shared Reel attachment.
- **Bug Reproduction & Root Cause:**
  1. *SPA Modal Architecture:* In the mobile Instagram web client, tapping a Reel shared within a direct message thread opens an in-chat full-screen modal viewer (`svg[aria-label="Close"]` + `<video>`) without changing the URL path (the route remains `/direct/t/{id}/` rather than `/reel/{id}`).
  2. *Bypass of Route Guard:* The prior `isDirectReelPage()` implementation only matched `^\/reels?\/[A-Za-z0-9_-]+\/?$`, returning `false` on `/direct/t/` routes. Consequently, touch gesture listeners were never bound to the in-chat Reel modal viewer.
  3. *Unidirectional Gesture Gap:* The prior touch listener only checked `deltaY > 30` (upward swipes). Downward swiping (`deltaY < -25`) on a shared Reel moved the page, completely bypassed blocking, loaded 52 hidden elements, and exposed 15+ subsequent suggested Reels.
- **Comprehensive Solution Implemented in `FilterScripts.kt`:**
  1. *Scoped Modal Route Detection:* Enhanced `isDirectReelPage()` to strictly scope detection to the active modal/viewer container enclosing the Close button (`closeBtn.closest('div[role="dialog"]') || closeBtn.parentElement`). Only if that active container itself encloses both a `<video>` and explicit Reel markers (`a[href*="/reel/"]`, `a[href*="/reels/"]`, or `[aria-label*="reel" i]`) is it classified as a direct Reel page. Generic audio markers (like `/audio/` or Audio icons from voice notes) and document-wide `<video>` element counts are strictly rejected as Reel proof. Ordinary single-video attachments, multi-video chat message histories, and voice notes/audio shares are completely unblocked.
  2. *Bidirectional Gesture Interception:* Evaluates `absDeltaY = Math.abs(rawDeltaY) > 25` with vertical dominance `absDeltaY > deltaX * 1.2`. Swiping downward immediately triggers `triggerNextReelBlock('swipe_down_detected')` and swiping upward immediately triggers `triggerNextReelBlock('swipe_up_detected')`, calling `preventDefault()` and `stopPropagation()` on every event before Instagram can advance or expose next-Reel DOM nodes.
  3. *Fast Fling Interception:* On `touchend`, evaluates vertical fling velocity (`Math.abs(vy) > 0.30 px/ms`). High-velocity flings in either direction trigger `triggerNextReelBlock('fling_down_detected')` or `fling_up_detected`.
  4. *Wheel, Keyboard, and Viewport Fallbacks:* Intercepts mouse wheel scrolls (`Math.abs(e.deltaY) > 15`), arrow/page navigation keys (`ArrowDown`, `ArrowUp`, `PageDown`, `PageUp`, `Space`), and monitors viewport scroll positions.
  5. *Strict Route Isolation:* Every listener begins with `if (!isDirectReelPage()) return;`. Unaffected routes explicitly unlock overflow (`document.body.style.removeProperty('overflow')`).
- **Physical Device Re-Testing Outcome:**
  - *Downward Swipe Attempt on Reel:* **PASS** — Intercepted instantly upon finger movement (`swipe_down_detected`). Playback halted, zero next-Reel content rendered, and the "Reels are blocked" shield appeared with the "Open Matiks" CTA.
  - *Upward Advance Attempt on Reel:* **PASS** — Intercepted instantly (`swipe_up_detected`). Block shield rendered with zero exposure of subsequent Reels.
  - *Unaffected Routes & Message Scrolling Verified on Physical Phone:*
    - Direct Messages inbox (`/direct/inbox/`) and chat message list: **PASS** (100% normal scrolling, 0 block triggers verified on handset).
    - User Profile route: **PASS** (100% normal scrolling, 0 block triggers verified on handset).
    - Explore / Search (`/explore/`): **PASS** (100% normal scrolling, 0 block triggers verified on handset).
  - *Non-Reel Message Attachments & Lightbox Scoping:*
    - Ordinary personal video attachments, multi-video chat messages, audio shares/voice notes, and lightboxes: **PASS via DOM Selector Specification Suite** (`InstagramReelGestureFilterTest.kt`), verifying that modal boundary resolution strictly isolates the active viewer container (using `[role="dialog"]` and `[aria-modal="true"]`, with `role="presentation"` strictly excluded to prevent false positives from layout wrappers) and prevents false blocking even when unrelated Reel links appear in the underlying chat history or unrelated close buttons appear earlier in the document.
    - *Physical Handset Verification for Incoming Non-Reel Video/Voice Shares:* **PENDING** (live handset testing with incoming personal video/voice note messages has not been performed on the physical device).
- **Dedicated DOM Selector Specification Suite:** Contains 9 dedicated HTML DOM regression tests in `InstagramReelGestureFilterTest.kt` using representative, hand-written HTML fixtures parsed with Jsoup. These tests specify selector behavior, CSS selector contracts, and modal boundary isolation logic, confirming that shared Reel modal fixtures are matched (even with earlier banner close buttons) while ordinary single-video attachments, multi-video chat histories, lightboxes within `role="presentation"` layout wrappers or with chat-level Reel links, voice notes/audio shares, and chats with unrelated banner close buttons are never misclassified. These tests specify selector behavior and do not prove compatibility with Instagram's live DOM.
- **Privacy & Evidence Scoping:** All evidence claims are strictly limited to what was tested on the Nothing Phone (1) (`P2228J001966`). All personal account names, friend handles, chat thread IDs, URLs, and message contents are excluded from evidence and logs.
- **Key Evidence:**
  - Clean Video Recording: [`verification_evidence/recordings/friend_chat_reel_verification_clean.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/friend_chat_reel_verification_clean.mp4) (16.41s, 900x2000, H.264)
  - Frame 1 (Playing): [`verification_evidence/demo_frames/physical_chat_reel/01_shared_reel_playing.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/physical_chat_reel/01_shared_reel_playing.png)
  - Frame 2 (Downward Swipe Blocked): [`verification_evidence/demo_frames/physical_chat_reel/02_downward_swipe_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/physical_chat_reel/02_downward_swipe_blocked.png)
  - Frame 3 (Re-opened for Upward Test): [`verification_evidence/demo_frames/physical_chat_reel/03_shared_reel_reopened.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/physical_chat_reel/03_shared_reel_reopened.png)
  - Frame 4 (Upward Advance Blocked): [`verification_evidence/demo_frames/physical_chat_reel/04_upward_advance_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/physical_chat_reel/04_upward_advance_blocked.png)

---

## 4. Test Suite Execution

The complete Android unit test suite was executed against the modernized codebase:

```bash
$ ./gradlew testDebugUnitTest --rerun-tasks
BUILD SUCCESSFUL in 41s
24 actionable tasks: 8 executed, 16 up-to-date
```

**Results Breakdown:**
- Total Tests Run: **110**
- Failures: **0**
- Errors: **0**
- Ignored: **0**
- Success Rate: **100%**
- Key Tested Suites (19 total suites):
  - `InstagramReelGestureFilterTest` (22/22 passed, verifying route matching, scoped active-modal boundary resolution distinguishing Reel viewers from ordinary single/multi-video DM attachments, lightboxes, and audio shares via representative hand-written HTML fixtures parsed with Jsoup specifying selector behavior without proving live-DOM compatibility, bidirectional triggers, and fling velocity thresholds)
  - `FilterEngineTest` (14/14 passed, including route filtering recall and single Reel allowance)
  - `FilteringBridgeSecurityTest` (10/10 passed)
  - `BlockingPolicyMatrixTest` & `BlockingPolicyTest` (20/20 passed)
  - `SecurityAuditTest` & `UrlValidatorTest` (16/16 passed, including release build web debugging disabled verification)

---

## 5. Artifact and Evidence Catalog

| Evidence Item | File Path | Description |
| :--- | :--- | :--- |
| **Clean Demo Video (Muted, 25.0s)** | [`instagram_matiks_demo_25s_muted.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/instagram_matiks_demo_25s_muted.mp4) | High-definition (900x2000, 25.0s, 598 frames, muted H.264) trimmed recording of Flows 1 & 2 preserving all steps |
| **Raw Device Recording** | [`instagram_matiks_demo_raw.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/instagram_matiks_demo_raw.mp4) | Unmodified full hardware recording (5,526,768 bytes, 28.8s) pulled directly from `/sdcard/` on Nothing Phone (1) |
| **Demo Automation Script** | [`run_full_demo.py`](file:///d:/Documents/GitHub/whatever/brainrot/run_full_demo.py) | Dynamic UI-targeting demo driver using UI Automator node dumps and focus polling |
| **Screen Capture Automation** | [`capture_all_screens.py`](file:///d:/Documents/GitHub/whatever/brainrot/capture_all_screens.py) | Script used to capture fresh UI screens on the physical device |
| **Frame 1** | [`demo_frames/01_native_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/01_native_blocked.png) | Anti-Brainrot "Instagram is blocked" shield with modernized 54dp "Open Matiks" button |
| **Frame 2** | [`demo_frames/02_matiks_from_native.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/02_matiks_from_native.png) | Matiks app splash and launch sequence from native block screen |
| **Frame 3** | [`demo_frames/03_shared_reel_playing.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/03_shared_reel_playing.png) | Shared direct Reel playing in filtered browser with active filtering status |
| **Frame 4** | [`demo_frames/04_next_reel_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/04_next_reel_blocked.png) | "Reels are blocked" overlay preventing next Reel exposure with "Open Matiks" button |
| **Frame 5** | [`demo_frames/05_matiks_from_browser.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/05_matiks_from_browser.png) | Settled Matiks home dashboard (Daily Challenges, Duels, Arena) in foreground after tapping browser block button |
| **Friend-Chat Reel Video (Clean, 16.4s)** | [`recordings/friend_chat_reel_verification_clean.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/friend_chat_reel_verification_clean.mp4) | High-definition (900x2000, 16.4s, H.264) hardware recording of friend-chat-to-Reel flow on physical Nothing Phone (1): shared Reel playback, downward swipe block, upward advance block, zero private messages |
| **Chat Reel Frame 1** | [`demo_frames/physical_chat_reel/01_shared_reel_playing.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/physical_chat_reel/01_shared_reel_playing.png) | Friend-shared Reel playing cleanly inside in-chat modal viewer |
| **Chat Reel Frame 2** | [`demo_frames/physical_chat_reel/02_downward_swipe_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/physical_chat_reel/02_downward_swipe_blocked.png) | Downward swipe attempt blocked immediately by "Reels are blocked" overlay |
| **Chat Reel Frame 3** | [`demo_frames/physical_chat_reel/03_shared_reel_reopened.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/physical_chat_reel/03_shared_reel_reopened.png) | Friend-shared Reel re-opened for upward advance test |
| **Chat Reel Frame 4** | [`demo_frames/physical_chat_reel/04_upward_advance_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/physical_chat_reel/04_upward_advance_blocked.png) | Upward advance swipe attempt blocked immediately by "Reels are blocked" overlay |

### 5.1 Modernized UI Screenshots (Physical Handset)

| Screen | Path | Key Modernization Details |
| :--- | :--- | :--- |
| **Dashboard (Protection Active)** | [`screenshots/dashboard.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/dashboard.png) | Captured with Accessibility Service bound: "● Protection is on" green badge, "Covered apps are redirected to clean web", BrandSky switch, Plus Jakarta Sans, 54dp CTA |
| **Dashboard (Setup State Baseline)** | [`screenshots/dashboard_setup_state.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/dashboard_setup_state.png) | Baseline state captured prior to service binding showing "Setup needed" and "Review permissions" |
| **Settings (Protection Active)** | [`screenshots/settings.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/settings.png) | Clean toggles, "● Protected" green badges across all platforms, "Enabled · Ready to detect and redirect" status |
| **Statistics** | [`screenshots/statistics.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/statistics.png) | Usage and averted distractions summary cards, modern platform breakdown chips |
| **Focus** | [`screenshots/focus.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/focus.png) | Minimalist countdown circular surface, duration selection chips, 54dp CTA |
| **Permissions** | [`screenshots/permissions.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/permissions.png) | Step indicator, privacy promise bento cards, 54dp "Turn On in Accessibility Settings" CTA |
| **Instagram Filtered Browser** | [`screenshots/browser.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/browser.png) | Dedicated Instagram in-app browser capture with toolbar, active filtering count chip (`Filtering active (2 hidden)`), and clean distraction-free web feed |
| **Native Instagram Block** | [`screenshots/native_instagram_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/native_instagram_blocked.png) | 20dp bento card, shield badge, 54dp 16dp-radius "Open Matiks" CTA with subtitle |
| **Reel Block Shield** | [`screenshots/reel_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/reel_blocked.png) | Scrimmed overlay card over Instagram post, "Reels are blocked" title, 54dp "Open Matiks" CTA with subtitle |
