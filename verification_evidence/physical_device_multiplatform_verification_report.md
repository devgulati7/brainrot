# Physical Device Multi-Platform Verification Report: YouTube, Facebook & Snapchat

**Execution Date:** 2026-11-25  
**Device Under Test:** Nothing Phone (1) (Model `A063`)  
**Device Serial:** `P2228J001966`  
**OS Version:** Android 15 (API 35, Build `V3.2-260206-1016`)  
**Target Architecture:** ARM64-v8a  
**Repository Branch:** `main` (Repository: `devgulati7/brainrot`)  
**Verification Script:** [`run_platforms_verification.py`](file:///d:/Documents/GitHub/whatever/brainrot/run_platforms_verification.py)  
**Structured Results:** [`verification_evidence/device_evidence/physical_device_platforms_verification.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/physical_device_platforms_verification.json)  
**Full-Rate Audit Directory:** [`verification_evidence/recordings/full_rate_audit/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/)

---

## 1. Executive Summary & Verification Matrix

Following the completion and freeze of the Instagram and Matiks flow on the physical Nothing Phone (1), this verification phase tested the remaining three priority platforms (**YouTube**, **Facebook**, and **Snapchat**) under strict physical-device testing protocols:
1. Only official installed apps were tested; zero test fixture substitution was permitted or performed.
2. Interception, content exposure, Matiks launching, master switch bypass toggle, in-app browser routing, and five repeated cold-launch attempts were verified directly on hardware.
3. **Core Scoping Conclusion:** YouTube and Snapchat are verified for reactive interception before their feeds/camera viewports are rendered. Facebook remains **UNAVAILABLE / UNTESTED ON DEVICE** (not installed). Crucially, **strict zero-visible-launch blocking remains unresolved**: both YouTube and Snapchat visibly render their official splash screens for approximately ~0.50s and ~0.77s of recording time (~0.9s and ~1.1s from launch injection) before Anti-Brainrot's `BlockingActivity` is brought forward. This flow does **not** constitute pre-launch blocking, and our strict product goal is not satisfied by an architecture that exposes target app splash windows.

| Platform | Official Package | Installed Version / Code | Status | Time from Launch to Blocker | Visible Splash Duration in Recording | Feed / Camera Content Exposed | Master Switch Bypass | Five Repeated Cold-Launch Attempts |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Facebook** | `com.facebook.katana` | **Not Installed** | **UNAVAILABLE / UNTESTED ON DEVICE** | N/A | N/A | N/A | N/A | N/A |
| **YouTube** | `com.google.android.youtube` | `21.46.522` / `1561314006` | **DEVICE_VERIFIED** (Feed Shielded; Zero-Launch Unresolved) | **~0.9s** (observed ~0.93s; ±0.3s poll) | **~0.50s** (frames 138–169 of 707 at 63.68 fps) | **NO (0%)** (No video recommendations or thumbnails) | Fully Verified (OFF=Open, ON=Blocked) | **5/5 (100%)** (~1.1s–~1.2s cold launch) |
| **Snapchat** | `com.snapchat.android` | `14.33.2.0` / `329272` | **DEVICE_VERIFIED** (Camera Shielded; Zero-Launch Unresolved) | **~1.1s** (observed ~1.12s; ±0.2s poll) | **~0.77s** (frames 100–144 of 630 at 56.87 fps) | **NO (0%)** (No camera viewport, stories, or chats) | Fully Verified (OFF=Open, ON=Blocked) | **5/5 (100%)** (~0.9s–~1.1s cold launch) |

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

### 3.2 Native Interception & Timing Differentiation
- **Execution:** Cold launch initiated via launcher intent (`monkey -p com.google.android.youtube -c android.intent.category.LAUNCHER 1`) with "Redirect Distraction Apps" active.
- **Timing Differentiation:**
  - **Approximate Time from Launch Injection to Blocker Window:** **~0.9s** (observed ~0.93s; measured with main loop focus-poll interval of 0.3s).
  - **Visible Splash Duration in Recording:** **~0.50s** (recorded across frames 138–169 of 707 total decoded frames at 63.68 fps).
- **Foreground Focus:** Transitioned to `com.antibrainrot.app/com.antibrainrot.app.ui.blocking.BlockingActivity`.
- **UI Verification:** Blocker displayed "YouTube is blocked" header, intentional boundary message, and the 54dp "Open Matiks" button (`[111,1266][969,1436]`).
- **Screen Recording Artifact:** [`verification_evidence/recordings/physical_youtube_launch_intercept.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/physical_youtube_launch_intercept.mp4) (1,445,852 bytes, 11.10s duration, SHA-256: `85D8C997D956B4E9578CA48B1A57B40627ADF1F4763FA6BB5AE602B49F3AA6ED`).

### 3.3 Reproducible Full-Rate Audit (100% Coverage of All 707 Frames)
- **Source Video Stream Audit:**
  - Raw FFprobe JSON: [`verification_evidence/recordings/full_rate_audit/ffprobe_youtube.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/ffprobe_youtube.json).
  - Duration: 11.101522 seconds | Average Frame Rate: 63.68 fps | Total Decoded Frames: 707.
- **Full-Coverage Contact Sheets:**
  - Generated into [`verification_evidence/recordings/full_rate_audit/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/) across 8 timestamp- and frame-labeled contact sheets (`10x10` tiles, 100 frames/sheet, labeled `F{n} | {pts}`):
    - [`youtube_contact_sheet_01.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/youtube_contact_sheet_01.png): Frames 0–99 (Launcher screen)
    - [`youtube_contact_sheet_02.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/youtube_contact_sheet_02.png): Frames 100–199 (Frames 100–137 launcher tap; Frames 138–169 dark splash screen; Frame 170 blocker appearance)
    - [`youtube_contact_sheet_03.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/youtube_contact_sheet_03.png) to [`youtube_contact_sheet_08.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/youtube_contact_sheet_08.png): Frames 200–706 (Settled blocker, "Open Matiks" tap, and transition to Matiks home)
- **Contact Sheet Review Findings:**
  - **Frames 138–169 (~0.50s):** Official YouTube dark splash window (background `RGB(15, 15, 15)` with centered white play badge) is clearly visible.
  - **0% Feed Content Exposed:** In all 707 frames, zero video thumbnails, recommended feeds, search bars, channel avatars, or comment sections appeared before `BlockingActivity`.
  - **Zero-Launch Product Goal:** **NOT MET**. The splash screen is visible, proving that reactive accessibility blocking cannot prevent the OS from creating and drawing the target app window.
- **Sampled 5-fps Directory:**
  - Separate sequential 5-fps reference samples (56 frames) are maintained in [`verification_evidence/recordings/frames_youtube_intercept/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/frames_youtube_intercept/).

### 3.4 "Open Matiks" CTA Verification
- **Action:** Automated UI tap executed on the "Open Matiks" primary card at `(540, 1326)`.
- **Result:** Foreground focus transitioned cleanly to `com.matiks.app/com.matiks.app.MainActivityDefault`. Matiks reached its home screen without crash or delay.
- **Screenshot Evidence:** [`verification_evidence/screenshots/screen_physical_youtube_matiks.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_matiks.png).

### 3.5 Master Switch Bypass & Resumption Verification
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

### 3.6 In-App Browser Usability & Shorts Shielding
1. **Normal Content Access:**
   - Navigated to `https://m.youtube.com/` in Anti-Brainrot's filtered in-app browser.
   - Web view rendered normal navigation and header with active filtering ("Filtering active (0 hidden)").
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_youtube_browser_normal.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_browser_normal.png).
2. **Short-Form Route Blocking:**
   - Navigated to `https://m.youtube.com/shorts` in the in-app browser.
   - `BlockedRouteShield` intercepted the route, displaying the full-screen modal: "Shorts are blocked" with actions to "Open Matiks", "Continue in Filtered Browser", and "Exit to Home".
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_youtube_browser_shorts_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_browser_shorts_blocked.png).

### 3.7 Five Repeated Cold-Launch Attempts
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

### 4.2 Native Interception & Timing Differentiation
- **Execution:** Cold launch initiated via launcher intent (`monkey -p com.snapchat.android -c android.intent.category.LAUNCHER 1`) with "Redirect Distraction Apps" active.
- **Timing Differentiation:**
  - **Approximate Time from Launch Injection to Blocker Window:** **~1.1s** (observed ~1.12s; measured with main loop focus-poll interval of 0.2s).
  - **Visible Splash Duration in Recording:** **~0.77s** (recorded across frames 100–144 of 630 total decoded frames at 56.87 fps, including 15 frames of window transition dimming).
- **Foreground Focus:** Transitioned to `com.antibrainrot.app/com.antibrainrot.app.ui.blocking.BlockingActivity`.
- **UI Verification:** Blocker rendered "Snapchat is blocked", "Intentional Boundary Active", wellbeing context text, and the 54dp "Open Matiks" button (`[111,1266][969,1436]`).
- **Screen Recording Artifact:** [`verification_evidence/recordings/physical_snapchat_launch_intercept.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/physical_snapchat_launch_intercept.mp4) (1,707,832 bytes, 11.08s duration, SHA-256: `4238FC7071589BB750DE6E562781B2C37C19CDB0820D5B670BF81589DAB6D6EB`).

### 4.3 Reproducible Full-Rate Audit (100% Coverage of All 630 Frames)
- **Source Video Stream Audit:**
  - Raw FFprobe JSON: [`verification_evidence/recordings/full_rate_audit/ffprobe_snapchat.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/ffprobe_snapchat.json).
  - Duration: 11.077178 seconds | Average Frame Rate: 56.87 fps | Total Decoded Frames: 630.
- **Full-Coverage Contact Sheets:**
  - Generated into [`verification_evidence/recordings/full_rate_audit/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/) across 7 timestamp- and frame-labeled contact sheets (`10x10` tiles, 100 frames/sheet, labeled `F{n} | {pts}`):
    - [`snapchat_contact_sheet_01.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/snapchat_contact_sheet_01.png): Frames 0–99 (Launcher screen)
    - [`snapchat_contact_sheet_02.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/snapchat_contact_sheet_02.png): Frames 100–199 (Frames 100–128 yellow splash screen; Frames 129–143 window transition fade; Frame 144 blocker appearance)
    - [`snapchat_contact_sheet_03.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/snapchat_contact_sheet_03.png) to [`snapchat_contact_sheet_07.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/snapchat_contact_sheet_07.png): Frames 200–629 (Settled blocker, "Open Matiks" tap, and transition to Matiks home)
- **Contact Sheet Review Findings:**
  - **Frames 100–144 (~0.77s):** Official Snapchat bright yellow splash screen (`RGB(255, 250, 0)` with centered white ghost silhouette) is clearly visible.
  - **0% Camera or Feed Content Exposed:** In all 630 frames, zero camera viewports, shutter controls, stories, snaps, chat lists, or Spotlight feeds appeared before `BlockingActivity`.
  - **Zero-Launch Product Goal:** **NOT MET**. The bright yellow splash screen is visible, proving that reactive accessibility blocking cannot prevent the OS from creating and drawing the target app window.
- **Sampled 5-fps Directory:**
  - Separate sequential 5-fps reference samples (55 frames) are maintained in [`verification_evidence/recordings/frames_snapchat_intercept/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/frames_snapchat_intercept/).

### 4.4 "Open Matiks" CTA Verification
- **Action:** Automated UI tap executed on the "Open Matiks" primary card at `(540, 1326)`.
- **Result:** Foreground focus transitioned cleanly to `com.matiks.app/com.matiks.app.MainActivityDefault`. Matiks opened directly to its home screen.
- **Screenshot Evidence:** [`verification_evidence/screenshots/screen_physical_snapchat_matiks.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_matiks.png).

### 4.5 Master Switch Bypass & Resumption Verification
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

### 4.6 In-App Browser Usability & Spotlight Shielding
1. **Normal Content Access:**
   - Navigated to `https://web.snapchat.com/` in Anti-Brainrot's filtered in-app browser.
   - Browser rendered the web portal interface with active filtering header ("Filtering active (0 hidden)"). Standard desktop/mobile web login and QR authentication prompt barriers were documented accurately without claims of authenticated feed access.
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_snapchat_browser_normal.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_browser_normal.png).
2. **Short-Form Route Blocking:**
   - Navigated to `https://www.snapchat.com/spotlight` in the in-app browser.
   - `BlockedRouteShield` intercepted the route, displaying the full-screen modal: "Reels are blocked" / short-form shield with actions to "Open Matiks", "Continue in Filtered Browser", and "Exit to Home".
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_snapchat_browser_spotlight_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_browser_spotlight_blocked.png).

### 4.7 Five Repeated Cold-Launch Attempts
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
  - Consequently, both YouTube's splash window (~0.50s in recording; ~0.9s from launch) and Snapchat's yellow splash screen (~0.77s in recording; ~1.1s from launch) are visibly exposed to the user before `BlockingActivity` is displayed.
  - This verification demonstrates that feed and camera content are protected from display, but does **not** achieve pre-launch zero-frame blocking.
- **Protected Folder Integrity:** The untracked directory `games or reading material/` remained untouched throughout the entire verification run.
