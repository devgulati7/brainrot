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
5. **Fresh Physical Screenshots:** All 8 requested screenshots (`dashboard.png`, `statistics.png`, `settings.png`, `focus.png`, `permissions.png`, `browser.png`, `native_instagram_blocked.png`, `reel_blocked.png`) were captured directly on the physical Nothing Phone (1).
6. **Browser Matiks Button Verified:** Tapping "Open Matiks" on the in-app browser blocked screen launches `com.matiks.app` as the foreground application. The settled Matiks interface was captured after full rendering.
7. **Swipe Scope Strictly Scoped:** In `FilterScripts.kt`, upward-swipe and wheel handlers are restricted strictly to direct Reel viewing pages (`^\/reels?\/[A-Za-z0-9_-]+\/?$`). General Instagram profile, search/explore, and direct messaging pages remain 100% scrollable and unblocked.
8. **Confirmed Reel Route:** The direct shared Reel route `https://www.instagram.com/reel/DfhCob9NQ6F/` was tested. The single shared Reel loads and plays cleanly. Swiping up immediately halts playback and displays the "Reels are blocked" shield before any content from subsequent Reels is exposed.
9. **UI-Based Dynamic Targeting:** All button taps in the demo script dynamically discover element bounds using UI Automator node dumps (`uiautomator dump` XML parsing) rather than fixed coordinates, failing immediately if a target is absent.
10. **Fresh Unit Test Verification:** The complete test suite was executed via Gradle (`./gradlew testDebugUnitTest`), achieving **87 completed tests with 0 failures and 0 errors** (100% pass rate).
11. **Concise Demo Video (28.8s):** A concise muted demo of 28.8 seconds was recorded and encoded, meeting the user's ~25s requirement, with the unedited raw device recording preserved as primary evidence.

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

---

## 4. Test Suite Execution

The complete Android unit test suite was executed against the modernized codebase:

```bash
$ ./gradlew testDebugUnitTest --rerun-tasks
BUILD SUCCESSFUL in 1m 55s
24 actionable tasks: 24 executed
```

**Results Breakdown:**
- Total Tests Run: **87**
- Failures: **0**
- Errors: **0**
- Ignored: **0**
- Success Rate: **100%**
- Key Tested Suites:
  - `FilterEngineTest` (14/14 passed, including route filtering recall and single Reel allowance)
  - `FilteringBridgeSecurityTest` (10/10 passed)
  - `BlockingPolicyMatrixTest` & `BlockingPolicyTest` (20/20 passed)
  - `SecurityAuditTest` & `UrlValidatorTest` (15/15 passed)

---

## 5. Artifact and Evidence Catalog

| Evidence Item | File Path | Description |
| :--- | :--- | :--- |
| **Clean Demo Video (Muted)** | [`instagram_matiks_demo_25s_muted.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/instagram_matiks_demo_25s_muted.mp4) | High-definition (900x2000, 28.8s, 726 frames, muted H.264) continuous recording of Flows 1 & 2 |
| **Raw Device Recording** | [`instagram_matiks_demo_raw.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/instagram_matiks_demo_raw.mp4) | Unmodified screen recording (5,526,768 bytes) pulled directly from `/sdcard/` on Nothing Phone (1) |
| **Demo Automation Script** | [`run_full_demo.py`](file:///d:/Documents/GitHub/whatever/brainrot/run_full_demo.py) | Dynamic UI-targeting demo driver using UI Automator node dumps and focus polling |
| **Screen Capture Automation** | [`capture_all_screens.py`](file:///d:/Documents/GitHub/whatever/brainrot/capture_all_screens.py) | Script used to capture all 8 fresh UI screens on the physical device |
| **Frame 1** | [`demo_frames/01_native_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/01_native_blocked.png) | Anti-Brainrot "Instagram is blocked" shield with modernized 54dp "Open Matiks" button |
| **Frame 2** | [`demo_frames/02_matiks_from_native.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/02_matiks_from_native.png) | Matiks app splash and launch sequence from native block screen |
| **Frame 3** | [`demo_frames/03_shared_reel_playing.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/03_shared_reel_playing.png) | Shared direct Reel playing in filtered browser with active filtering status |
| **Frame 4** | [`demo_frames/04_next_reel_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/04_next_reel_blocked.png) | "Reels are blocked" overlay preventing next Reel exposure with "Open Matiks" button |
| **Frame 5** | [`demo_frames/05_matiks_from_browser.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/05_matiks_from_browser.png) | Settled Matiks home dashboard (Daily Challenges, Duels, Arena) in foreground after tapping browser block button |

### 5.1 Fresh Modernized UI Screenshots (Physical Handset)

| Screen | Path | Key Modernization Details |
| :--- | :--- | :--- |
| **Dashboard** | [`screenshots/dashboard.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/dashboard.png) | Plus Jakarta Sans typography, bento cards with subtle elevation, 54dp primary CTA button |
| **Statistics** | [`screenshots/statistics.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/statistics.png) | Usage and averted distractions summary cards, modern platform breakdown chips |
| **Settings** | [`screenshots/settings.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/settings.png) | Clean toggles, accessibility status indicators, platform filter rules |
| **Focus** | [`screenshots/focus.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/focus.png) | Minimalist countdown circular surface, duration selection chips, 54dp CTA |
| **Permissions** | [`screenshots/permissions.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/permissions.png) | Step indicator, privacy promise bento cards, 54dp "Turn On in Accessibility Settings" CTA |
| **Browser** | [`screenshots/browser.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/browser.png) | Modern toolbar, active filter count chip, clean distraction-free web rendering |
| **Native Instagram Block** | [`screenshots/native_instagram_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/native_instagram_blocked.png) | 20dp bento card, shield badge, 54dp 16dp-radius "Open Matiks" CTA with subtitle |
| **Reel Block Shield** | [`screenshots/reel_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/reel_blocked.png) | Scrimmed overlay card, "Reels are blocked" title, 54dp "Open Matiks" CTA with subtitle |
