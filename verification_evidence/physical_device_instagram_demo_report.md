# Physical Device Instagram & Matiks Verification Report

**Verification Date:** 2026-11-25  
**Device Identifier:** `P2228J001966`  
**Device Model:** Nothing Phone (1) (`A063`)  
**Android OS Version:** Android 15 (API 35)  
**Execution Environment:** Physical Hardware via USB Debugging (Zero Test Fixture Substitutions)

---

## 1. Executive Summary

This report documents the end-to-end verification of the Instagram distraction-interception and Matiks redirection flows conducted directly on the physical Nothing Phone (1).

All requirements from the review audit were implemented and physically confirmed:
1. **Swipe Scope Strictly Scoped:** In `FilterScripts.kt`, upward-swipe and wheel handlers are restricted strictly to direct Reel viewing pages (`^\/reels?\/[A-Za-z0-9_-]+\/?$`). General Instagram profile, search/explore, and direct messaging pages remain 100% scrollable and unblocked.
2. **Browser Matiks Button Verified:** Tapping "Play Matiks instead" on the in-app browser blocked screen launches `com.matiks.app` as the foreground application. The settled Matiks interface was captured after full rendering.
3. **Confirmed Reel Route:** The direct shared Reel route `https://www.instagram.com/reel/DfhCob9NQ6F/` was tested. The single shared Reel loads and plays cleanly. Swiping up immediately halts playback and displays the "Reels are blocked" shield before any content from subsequent Reels is exposed.
4. **UI-Based Dynamic Targeting:** All button taps in the demo script dynamically discover element bounds using UI Automator node dumps (`uiautomator dump` XML parsing) rather than fixed coordinates, failing immediately if a target is absent.
5. **Fresh Unit Test Verification:** The complete test suite was executed via Gradle (`./gradlew testDebugUnitTest`), achieving **87 completed tests with 0 failures and 0 errors** (100% pass rate).
6. **Artifact Preservation:** All primary recordings, clean muted transcodes, and extracted verification frames have been recorded and indexed.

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

---

## 3. Detailed Verification Results

### 3.1 Flow 1: Native Instagram Interception & Redirection

- **Action:** Launched the official native Instagram app (`com.instagram.android/com.instagram.android.activity.MainTabActivity`).
- **Observation:** Anti-Brainrot's accessibility service detected Instagram launch and immediately presented `BlockingActivity` with the prominent heading **"Instagram is blocked"** and the primary action button **"Play a 1-minute Matiks duel instead"**.
- **UI Targeting:** UI Automator dynamically parsed bounds `[245,1325][835,1374]` for `"Play a 1-minute Matiks duel instead"` and executed a center tap at `(540, 1349)`.
- **Outcome:** `com.matiks.app` immediately launched and gained foreground focus (`mCurrentFocus=Window{... com.matiks.app/com.matiks.app.MainActivityDefault}`).
- **Key Evidence:**
  - Block Screen Frame: [`01_native_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/01_native_blocked.png)
  - Matiks Loaded Frame: [`02_matiks_from_native.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/02_matiks_from_native.png)

### 3.2 Flow 2: In-App Browser Single Reel Allowance & Advance Blocking

- **Action:** Opened `https://www.instagram.com/reel/DfhCob9NQ6F/` inside Anti-Brainrot's in-app filtered browser (`MainActivity` with singleTask routing to `BrowserScreen`).
- **Initial Playback:** The single shared Reel loaded successfully (`FilterResult.Allowed` for `allowedDirectUrl`). Video playback initiated and displayed the creator, description, and interactive controls without disruption.
- **Advance Gesture:** Performed an upward swipe (`input swipe 540 1600 540 600 250`) to attempt scrolling to the next Reel.
- **Interception & Blanking:** The touch handler detected the upward progression on `isDirectReelPage()`, paused all video elements, set `overflow: hidden`, and dispatched the `blockedRoute` bridge message. The in-app overlay appeared with title **"Reels are blocked"**, body **"You watched your shared Reel. Endless scrolling to subsequent Reels is blocked to protect your focus."**, and action **"Play Matiks instead"**. Zero frames of subsequent Reel content were exposed.
- **UI Targeting & Redirection:** UI Automator dynamically parsed bounds `[378,1404][702,1453]` for `"Play Matiks instead"` and executed a center tap at `(540, 1428)`.
- **Outcome:** `com.matiks.app` gained foreground window focus. Matiks was held for 5.0 seconds until its home dashboard (Daily Challenges, Duels, Arena) rendered completely.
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

The Android unit test suite was executed against the modified codebase:

```bash
$ ./gradlew testDebugUnitTest
BUILD SUCCESSFUL in 1m 4s
24 actionable tasks: 13 executed, 11 up-to-date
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
| **Clean Demo Video (Muted)** | [`instagram_matiks_demo_25s_muted.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/instagram_matiks_demo_25s_muted.mp4) | High-definition (900x2000, 37.05s, 1042 frames, muted) continuous recording of Flows 1 & 2 |
| **Raw Device Recording** | [`instagram_matiks_demo_raw.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/instagram_matiks_demo_raw.mp4) | Unmodified screen recording pulled directly from `/sdcard/` on Nothing Phone (1) |
| **Demo Automation Script** | [`run_full_demo.py`](file:///d:/Documents/GitHub/whatever/brainrot/run_full_demo.py) | Dynamic UI-targeting demo driver using UI Automator node dumps and focus polling |
| **Frame 1** | [`demo_frames/01_native_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/01_native_blocked.png) | Anti-Brainrot "Instagram is blocked" shield with "Play a 1-minute Matiks duel instead" |
| **Frame 2** | [`demo_frames/02_matiks_from_native.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/02_matiks_from_native.png) | Matiks app splash and launch sequence from native block screen |
| **Frame 3** | [`demo_frames/03_shared_reel_playing.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/03_shared_reel_playing.png) | Shared direct Reel playing in filtered browser with active filtering status |
| **Frame 4** | [`demo_frames/04_next_reel_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/04_next_reel_blocked.png) | "Reels are blocked" overlay preventing next Reel exposure with "Play Matiks instead" button |
| **Frame 5** | [`demo_frames/05_matiks_from_browser.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/05_matiks_from_browser.png) | Settled Matiks home dashboard in foreground after tapping browser block button |
