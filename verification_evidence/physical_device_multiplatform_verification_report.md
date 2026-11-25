# Physical Device Multi-Platform Verification Report: YouTube, Facebook & Snapchat

**Execution Date:** 2026-11-25  
**Device Under Test:** Nothing Phone (1) (Model `A063`)  
**Device Serial:** `P2228J001966`  
**OS Version:** Android 15 (API 35, Build `V3.2-260206-1016`)  
**Target Architecture:** ARM64-v8a  
**Repository Branch:** `main` (Repository: `devgulati7/brainrot`)  
**Verification Script:** [`run_platforms_verification.py`](file:///d:/Documents/GitHub/whatever/brainrot/run_platforms_verification.py)  
**Structured Results:** [`verification_evidence/device_evidence/physical_device_platforms_verification.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/physical_device_platforms_verification.json)

---

## 1. Executive Summary & Verification Matrix

Following the completion and freeze of the Instagram and Matiks flow on the physical Nothing Phone (1), this verification phase tested the remaining three priority platforms (**YouTube**, **Facebook**, and **Snapchat**) under strict physical-device testing protocols:
1. Only official installed apps were tested; zero test fixture substitution was permitted or performed.
2. Interception, content exposure, Matiks launching, master switch bypass toggle, in-app browser routing, and five repeated cold-launch attempts were verified directly on hardware.
3. **Core Scoping Conclusion:** YouTube and Snapchat are verified for reactive interception before their feeds/camera feeds are rendered. Facebook remains **UNAVAILABLE / UNTESTED ON DEVICE** (not installed). Crucially, **strict zero-visible-launch blocking remains unresolved**: both YouTube and Snapchat visibly render their official splash screens for approximately ~0.9s and ~1.1s before Anti-Brainrot's `BlockingActivity` is brought forward. This flow does **not** constitute pre-launch blocking, and our strict product goal is not satisfied by an architecture that exposes target app splash windows.

| Platform | Official Package | Installed Version / Code | Status | Approx Interception Latency | Target Splash Screen Visible | Feed / Camera Content Exposed | Master Switch Bypass | Five Repeated Cold-Launch Attempts |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Facebook** | `com.facebook.katana` | **Not Installed** | **UNAVAILABLE / UNTESTED ON DEVICE** | N/A | N/A | N/A | N/A | N/A |
| **YouTube** | `com.google.android.youtube` | `21.46.522` / `1561314006` | **DEVICE_VERIFIED** (Feed Shielded; Zero-Launch Unresolved) | **~0.9s** (observed ~0.93s; ±0.3s poll) | **YES** (Visible dark splash window ~0.9s) | **NO (0%)** (No video recommendations or thumbnails) | Fully Verified (OFF=Open, ON=Blocked) | **5/5 (100%)** (~1.1s–~1.2s cold launch) |
| **Snapchat** | `com.snapchat.android` | `14.33.2.0` / `329272` | **DEVICE_VERIFIED** (Camera Shielded; Zero-Launch Unresolved) | **~1.1s** (observed ~1.12s; ±0.2s poll) | **YES** (Visible yellow ghost splash ~1.1s) | **NO (0%)** (No camera viewport, stories, or chats) | Fully Verified (OFF=Open, ON=Blocked) | **5/5 (100%)** (~0.9s–~1.1s cold launch) |

---

## 2. Platform 1: Facebook (`com.facebook.katana`)

### 2.1 Inspection Result
- **Package Status:** `com.facebook.katana` is **NOT INSTALLED** on the physical handset (`pm list packages | grep -E 'facebook|katana'` returned empty).
- **Formal Status:** **`UNAVAILABLE / UNTESTED ON DEVICE`**.
- **Protocol Adherence:** In accordance with explicit user instructions ("*If it is not installed, mark it UNAVAILABLE / UNTESTED; do not use a fixture as a substitute*"), no mock package, stub, or emulator fixture was substituted. Testing for Facebook is formally withheld until the official Facebook application is installed on a physical test device.

---

## 3. Platform 2: YouTube (`com.google.android.youtube`)

### 3.1 App Identification
- **Package Name:** `com.google.android.youtube`
- **Installed Version:** `21.46.522` (versionCode `1561314006`)
- **Binary Source:** Official Google Play Store installation on device `P2228J001966`.

### 3.2 Native Interception & Content Exposure Analysis
- **Execution:** Cold launch initiated via launcher intent (`monkey -p com.google.android.youtube -c android.intent.category.LAUNCHER 1`) with "Redirect Distraction Apps" active.
- **Interception Timing:** Observed transition at **~0.9s** (observed ~0.93s; measured with main loop focus-poll interval of 0.3s).
- **Foreground Focus:** Transitioned to `com.antibrainrot.app/com.antibrainrot.app.ui.blocking.BlockingActivity`.
- **UI Verification:** Blocker displayed "YouTube is blocked" header, intentional boundary message, and the 54dp "Open Matiks" button (`[111,1266][969,1436]`).
- **Screen Recording:** [`verification_evidence/recordings/physical_youtube_launch_intercept.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/physical_youtube_launch_intercept.mp4) (1,445,852 bytes, 11.10s duration).
- **Comprehensive Frame-by-Frame Decode Review (707 Raw Frames):**
  - All 707 individual frames of the recording were decoded via `ffmpeg -vsync 0`:
    - **Frames 1–137 (0.00s – 2.15s):** Home screen and launcher icon tap transition.
    - **Frames 138–169 (2.16s – 2.65s):** Official YouTube dark splash window (system dark theme background `RGB(15, 15, 15)` with centered YouTube play badge `RGB(255, 254, 255)`) is **clearly visible on screen for ~0.5s of recording time (approx ~0.9s from launch injection)** before the blocker covers it.
    - **Frame 170 onwards (2.67s+):** Anti-Brainrot `BlockingActivity` surface occupies foreground display (`RGB(248, 249, 252)` background, `RGB(71, 78, 90)` text).
  - **Feed Exposure Conclusion:** **0% feed content exposed**. No video thumbnails, home feed recommendations, channel avatars, search bars, or comments appeared in any frame prior to the blocker.
  - **Zero-Launch Product Goal Assessment:** **UNRESOLVED / NOT MET**. The native app process is initiated by the OS and its splash window is visibly rendered to the user. This reactive accessibility interception cannot prevent the native app window from opening.
- **Sampled Frames Directory:**
  - Output folder [`verification_evidence/recordings/frames_youtube_intercept/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/frames_youtube_intercept/) was wiped clean before extraction.
  - Exactly **56 frames** (at 5 fps across the 11.1s recording) were extracted and verified matching the video duration.

### 3.3 "Open Matiks" CTA Verification
- **Action:** Automated UI tap executed on the "Open Matiks" primary card at `(540, 1326)`.
- **Result:** Foreground focus transitioned cleanly to `com.matiks.app/com.matiks.app.MainActivityDefault`. Matiks reached its home screen without crash or delay.
- **Screenshot Evidence:** [`verification_evidence/screenshots/screen_physical_youtube_matiks.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_matiks.png).

### 3.4 Master Switch Bypass & Resumption Verification
1. **Master Switch OFF**:
   - Toggled "Redirect Distraction Apps" switch to OFF via Anti-Brainrot Dashboard UI at `(922, 688)`.
   - Launched YouTube official app.
   - Result: YouTube opened normally into its primary activity (`com.google.android.youtube/com.google.android.youtube.app.honeycomb.Shell$HomeActivity`). Feeds and navigation were fully accessible.
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_youtube_master_off_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_master_off_accessible.png) (1,198,761 bytes).
2. **Master Switch ON**:
   - Re-toggled "Redirect Distraction Apps" switch to ON at `(922, 694)`.
   - Re-launched YouTube official app.
   - Result: Interception resumed immediately into `BlockingActivity` (`mCurrentFocus=Window{beaef5c u0 com.antibrainrot.app/...BlockingActivity}`).
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_youtube_master_on_reblocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_master_on_reblocked.png).

### 3.5 In-App Browser Usability & Shorts Shielding
1. **Normal Content Access:**
   - Navigated to `https://m.youtube.com/` in Anti-Brainrot's filtered in-app browser.
   - Web view rendered normal navigation and header with active filtering ("Filtering active (0 hidden)").
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_youtube_browser_normal.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_browser_normal.png).
2. **Short-Form Route Blocking:**
   - Navigated to `https://m.youtube.com/shorts` in the in-app browser.
   - `BlockedRouteShield` intercepted the route, displaying the full-screen modal: "Shorts are blocked" with actions to "Open Matiks", "Continue in Filtered Browser", and "Exit to Home".
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_youtube_browser_shorts_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_browser_shorts_blocked.png).

### 3.6 Five Repeated Cold-Launch Attempts
Each attempt executed a full cold cycle: force-stopping YouTube (`am force-stop com.google.android.youtube`), returning to home (`input keyevent 3`), waiting 1.0s for the window manager to settle, and launching cold via launcher intent. Measured using a focus polling interval of 0.3s:

| Attempt | Approx Interception Latency | Resulting Focus | Screenshot Evidence | Result |
| :--- | :--- | :--- | :--- | :--- |
| **Attempt 1** | **~1.2s** (poll interval: 0.3s) | `BlockingActivity` (t94) | [`youtube_cold_launch_iter_1.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/youtube_cold_launch_iter_1.png) | **BLOCKED** |
| **Attempt 2** | **~1.1s** (poll interval: 0.3s) | `BlockingActivity` (t94) | [`youtube_cold_launch_iter_2.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/youtube_cold_launch_iter_2.png) | **BLOCKED** |
| **Attempt 3** | **~1.1s** (poll interval: 0.3s) | `BlockingActivity` (t94) | [`youtube_cold_launch_iter_3.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/youtube_cold_launch_iter_3.png) | **BLOCKED** |
| **Attempt 4** | **~1.2s** (poll interval: 0.3s) | `BlockingActivity` (t94) | [`youtube_cold_launch_iter_4.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/youtube_cold_launch_iter_4.png) | **BLOCKED** |
| **Attempt 5** | **~1.1s** (poll interval: 0.3s) | `BlockingActivity` (t94) | [`youtube_cold_launch_iter_5.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/youtube_cold_launch_iter_5.png) | **BLOCKED** |

**Five-Attempt Cold Launch Interception Rate: 5/5 (100% Interception, 0 Failures)**.

---

## 4. Platform 3: Snapchat (`com.snapchat.android`)

### 4.1 App Identification
- **Package Name:** `com.snapchat.android`
- **Installed Version:** `14.33.2.0` (versionCode `329272`)
- **Binary Source:** Official Google Play Store installation on device `P2228J001966`.

### 4.2 Native Interception & Content Exposure Analysis
- **Execution:** Cold launch initiated via launcher intent (`monkey -p com.snapchat.android -c android.intent.category.LAUNCHER 1`) with "Redirect Distraction Apps" active.
- **Interception Timing:** Observed transition at **~1.1s** (observed ~1.12s; measured with main loop focus-poll interval of 0.2s).
- **Foreground Focus:** Transitioned to `com.antibrainrot.app/com.antibrainrot.app.ui.blocking.BlockingActivity`.
- **UI Verification:** Blocker rendered "Snapchat is blocked", "Intentional Boundary Active", wellbeing context text, and the 54dp "Open Matiks" button (`[111,1266][969,1436]`).
- **Screen Recording:** [`verification_evidence/recordings/physical_snapchat_launch_intercept.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/physical_snapchat_launch_intercept.mp4) (1,707,832 bytes, 11.08s duration).
- **Comprehensive Frame-by-Frame Decode Review (630 Raw Frames):**
  - All 630 individual frames of the recording were decoded via `ffmpeg -vsync 0`:
    - **Frames 1–99 (0.00s – 1.74s):** Home screen and launcher icon tap transition.
    - **Frames 100–128 (1.75s – 2.25s):** Official Snapchat bright yellow splash screen (`RGB(255, 250, 0)` with centered white ghost silhouette) is **clearly visible on screen for ~0.5s of recording time (approx ~1.1s from launch injection)** before the blocker covers it.
    - **Frames 129–143 (2.26s – 2.51s):** Window transition dimming/fade as Snapchat yields focus.
    - **Frame 144 onwards (2.53s+):** Anti-Brainrot `BlockingActivity` surface occupies foreground display (`RGB(248, 249, 252)` background, `RGB(61, 70, 83)` text).
  - **Camera & Feed Exposure Conclusion:** **0% camera or feed content exposed**. No camera viewports, shutter controls, stories, snaps, chat lists, or Spotlight feeds appeared in any frame prior to the blocker.
  - **Zero-Launch Product Goal Assessment:** **UNRESOLVED / NOT MET**. The native app process is initiated by the OS and its bright yellow splash screen is visibly rendered to the user. This reactive accessibility interception cannot prevent the native app window from opening.
- **Sampled Frames Directory:**
  - Output folder [`verification_evidence/recordings/frames_snapchat_intercept/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/frames_snapchat_intercept/) was wiped clean before extraction.
  - Exactly **55 frames** (at 5 fps across the 11.08s recording) were extracted and verified matching the video duration.

### 4.3 "Open Matiks" CTA Verification
- **Action:** Automated UI tap executed on the "Open Matiks" primary card at `(540, 1326)`.
- **Result:** Foreground focus transitioned cleanly to `com.matiks.app/com.matiks.app.MainActivityDefault`. Matiks opened directly to its home screen.
- **Screenshot Evidence:** [`verification_evidence/screenshots/screen_physical_snapchat_matiks.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_matiks.png).

### 4.4 Master Switch Bypass & Resumption Verification
1. **Master Switch OFF**:
   - Toggled "Redirect Distraction Apps" switch to OFF via Anti-Brainrot Dashboard UI at `(922, 688)`.
   - Launched Snapchat official app.
   - Result: Snapchat opened normally into its primary activity (`com.snapchat.android/com.snapchat.android.LandingPageActivity`). Camera/landing UI was accessible.
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_snapchat_master_off_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_master_off_accessible.png).
2. **Master Switch ON**:
   - Re-toggled "Redirect Distraction Apps" switch to ON at `(922, 694)`.
   - Re-launched Snapchat official app.
   - Result: Interception resumed immediately into `BlockingActivity` (`mCurrentFocus=Window{d61efb6 u0 com.antibrainrot.app/...BlockingActivity}`).
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_snapchat_master_on_reblocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_master_on_reblocked.png).

### 4.5 In-App Browser Usability & Spotlight Shielding
1. **Normal Content Access:**
   - Navigated to `https://web.snapchat.com/` in Anti-Brainrot's filtered in-app browser.
   - Browser rendered the web portal interface with active filtering header ("Filtering active (0 hidden)"). Standard desktop/mobile web login and QR authentication prompt barriers were documented accurately without claims of authenticated feed access.
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_snapchat_browser_normal.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_browser_normal.png).
2. **Short-Form Route Blocking:**
   - Navigated to `https://www.snapchat.com/spotlight` in the in-app browser.
   - `BlockedRouteShield` intercepted the route, displaying the full-screen modal: "Reels are blocked" / short-form shield with actions to "Open Matiks", "Continue in Filtered Browser", and "Exit to Home".
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_snapchat_browser_spotlight_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_browser_spotlight_blocked.png).

### 4.6 Five Repeated Cold-Launch Attempts
Each attempt executed a full cold cycle: force-stopping Snapchat (`am force-stop com.snapchat.android`), returning to home (`input keyevent 3`), waiting 1.0s for the window manager to settle, and launching cold via launcher intent. Measured using a focus polling interval of 0.2s:

| Attempt | Approx Interception Latency | Resulting Focus | Screenshot Evidence | Result |
| :--- | :--- | :--- | :--- | :--- |
| **Attempt 1** | **~1.0s** (poll interval: 0.2s) | `BlockingActivity` (t102) | [`snapchat_cold_launch_iter_1.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/snapchat_cold_launch_iter_1.png) | **BLOCKED** |
| **Attempt 2** | **~0.9s** (poll interval: 0.2s) | `BlockingActivity` (t102) | [`snapchat_cold_launch_iter_2.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/snapchat_cold_launch_iter_2.png) | **BLOCKED** |
| **Attempt 3** | **~1.0s** (poll interval: 0.2s) | `BlockingActivity` (t102) | [`snapchat_cold_launch_iter_3.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/snapchat_cold_launch_iter_3.png) | **BLOCKED** |
| **Attempt 4** | **~1.1s** (poll interval: 0.2s) | `BlockingActivity` (t102) | [`snapchat_cold_launch_iter_4.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/snapchat_cold_launch_iter_4.png) | **BLOCKED** |
| **Attempt 5** | **~0.9s** (poll interval: 0.2s) | `BlockingActivity` (t102) | [`snapchat_cold_launch_iter_5.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/snapchat_cold_launch_iter_5.png) | **BLOCKED** |

**Five-Attempt Cold Launch Interception Rate: 5/5 (100% Interception, 0 Failures)**.

---

## 5. Scope Boundary & Technical Disclosures

- **Hardware Scope:** All results in this report were observed, recorded, and verified strictly on a physical **Nothing Phone (1)** (Android 15, API 35, Build `V3.2-260206-1016`, Serial `P2228J001966`).
- **Platform Availability:**
  - **YouTube (`com.google.android.youtube`):** Officially installed, tested, and device-verified for interception before algorithmic feed display.
  - **Snapchat (`com.snapchat.android`):** Officially installed, tested, and device-verified for interception before camera viewport/story display.
  - **Facebook (`com.facebook.katana`):** Not installed on device; declared UNAVAILABLE / UNTESTED ON DEVICE.
- **Strict Zero-Visible-Launch Product Goal Remains Unresolved:**
  - Under consumer Accessibility Service architectures, Android allows the OS and target application to initialize and render the initial window frame (splash screen) before firing `TYPE_WINDOW_STATE_CHANGED` events to the accessibility service.
  - Consequently, both YouTube's splash window (~0.9s) and Snapchat's yellow splash screen (~1.1s) are visibly exposed to the user before `BlockingActivity` is displayed.
  - This verification demonstrates that feed and camera content are protected from display, but does **not** achieve pre-launch zero-frame blocking.
- **Protected Folder Integrity:** The untracked directory `games or reading material/` remained untouched throughout the entire verification run.
