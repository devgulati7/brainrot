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
2. Interception, content exposure, Matiks launching, master switch bypass toggle, in-app browser routing, and 5-iteration burst repeatability were verified directly on hardware.

| Platform | Official Package | Installed Version / Code | Status | Native Interception Latency | Content Exposure Before Blocker | Master Switch Bypass | In-App Browser Usability | 5-Iteration Burst Pass Rate |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Facebook** | `com.facebook.katana` | **Not Installed** | **UNAVAILABLE / UNTESTED ON DEVICE** | N/A | N/A | N/A | N/A | N/A |
| **YouTube** | `com.google.android.youtube` | `21.46.522` / `1561314006` | **DEVICE_VERIFIED** | **0.93s** | **0%** (Splash-only) | Fully Verified (OFF=Open, ON=Blocked) | Verified (`m.youtube.com` normal, `/shorts` shielded) | **5/5 (100%)** (Avg: 1.14s) |
| **Snapchat** | `com.snapchat.android` | `14.33.2.0` / `329272` | **DEVICE_VERIFIED** | **1.12s** | **0%** (Splash-only) | Fully Verified (OFF=Open, ON=Blocked) | Verified (`web.snapchat.com` portal, `/spotlight` shielded) | **5/5 (100%)** (Avg: 0.97s) |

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
- **Execution:** Launched from home launcher intent via `monkey -p com.google.android.youtube -c android.intent.category.LAUNCHER 1` with "Redirect Distraction Apps" active.
- **Interception Latency:** **0.93 seconds**.
- **Foreground Focus:** Transitioned immediately to `com.antibrainrot.app/com.antibrainrot.app.ui.blocking.BlockingActivity`.
- **UI Verification:** Blocker displayed "YouTube is blocked" header, calm wellbeing explanation, and the 54dp "Open Matiks" button (`[111,1266][969,1436]`).
- **Screen Recording:** [`verification_evidence/recordings/physical_youtube_launch_intercept.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/physical_youtube_launch_intercept.mp4) (1,445,852 bytes).
- **Frame Extraction & Content Exposure:**
  - 76 individual frames extracted at 5 fps: [`verification_evidence/recordings/frames_youtube_intercept/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/frames_youtube_intercept/).
  - Inspection confirms that during app initialization, only the official YouTube red splash screen was rendered. Zero video thumbnails, recommended feeds, search bars, or algorithmic content were displayed prior to `BlockingActivity` occupying the display.
  - Content Exposure: **0%**.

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

### 3.6 Five-Iteration Burst Interception Repeatability
Five consecutive cold launches were executed with "Redirect Distraction Apps" enabled:

| Iteration | Interception Latency | Resulting Focus | Screenshot Evidence | Result |
| :--- | :--- | :--- | :--- | :--- |
| **Attempt 1** | **1.16s** | `BlockingActivity` (t94) | [`youtube_burst_iter_1.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/youtube_burst_iter_1.png) | **PASS** |
| **Attempt 2** | **1.12s** | `BlockingActivity` (t94) | [`youtube_burst_iter_2.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/youtube_burst_iter_2.png) | **PASS** |
| **Attempt 3** | **1.13s** | `BlockingActivity` (t94) | [`youtube_burst_iter_3.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/youtube_burst_iter_3.png) | **PASS** |
| **Attempt 4** | **1.15s** | `BlockingActivity` (t94) | [`youtube_burst_iter_4.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/youtube_burst_iter_4.png) | **PASS** |
| **Attempt 5** | **1.13s** | `BlockingActivity` (t94) | [`youtube_burst_iter_5.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/youtube_burst_iter_5.png) | **PASS** |

**Repeatability Score: 5/5 (100% Interception, 0 Failures)**.

---

## 4. Platform 3: Snapchat (`com.snapchat.android`)

### 4.1 App Identification
- **Package Name:** `com.snapchat.android`
- **Installed Version:** `14.33.2.0` (versionCode `329272`)
- **Binary Source:** Official Google Play Store installation on device `P2228J001966`.

### 4.2 Native Interception & Content Exposure Analysis
- **Execution:** Launched from home launcher intent via `monkey -p com.snapchat.android -c android.intent.category.LAUNCHER 1` with "Redirect Distraction Apps" active.
- **Interception Latency:** **1.12 seconds**.
- **Foreground Focus:** Transitioned immediately to `com.antibrainrot.app/com.antibrainrot.app.ui.blocking.BlockingActivity`.
- **UI Verification:** Blocker rendered "Snapchat is blocked", "Intentional Boundary Active", wellbeing context text, and the 54dp "Open Matiks" button (`[111,1266][969,1436]`).
- **Screen Recording:** [`verification_evidence/recordings/physical_snapchat_launch_intercept.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/physical_snapchat_launch_intercept.mp4) (1,707,832 bytes).
- **Frame Extraction & Content Exposure:**
  - 55 individual frames extracted at 5 fps: [`verification_evidence/recordings/frames_snapchat_intercept/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/frames_snapchat_intercept/).
  - Inspection confirms that during app initialization, only the official yellow Snapchat ghost splash screen was visible. Zero camera viewports, stories, snaps, chat lists, or discovery feeds were exposed prior to `BlockingActivity`.
  - Content Exposure: **0%**.

### 4.3 "Open Matiks" CTA Verification
- **Action:** Automated UI tap executed on the "Open Matiks" primary card at `(540, 1326)`.
- **Result:** Foreground focus transitioned cleanly to `com.matiks.app/com.matiks.app.MainActivityDefault`. Matiks opened directly to its home screen.
- **Screenshot Evidence:** [`verification_evidence/screenshots/screen_physical_snapchat_matiks.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_matiks.png).

### 4.4 Master Switch Bypass & Resumption Verification
1. **Master Switch OFF**:
   - Toggled "Redirect Distraction Apps" switch to OFF via Anti-Brainrot Dashboard UI at `(922, 688)`.
   - Launched Snapchat official app.
   - Result: Snapchat opened normally into its primary activity (`com.snapchat.android/com.snapchat.android.LandingPageActivity`). Camera/landing UI was accessible.
   - Screenshot Evidence:** [`verification_evidence/screenshots/screen_physical_snapchat_master_off_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_master_off_accessible.png).
2. **Master Switch ON**:
   - Re-toggled "Redirect Distraction Apps" switch to ON at `(922, 694)`.
   - Re-launched Snapchat official app.
   - Result: Interception resumed immediately into `BlockingActivity` (`mCurrentFocus=Window{d61efb6 u0 com.antibrainrot.app/...BlockingActivity}`).
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_snapchat_master_on_reblocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_master_on_reblocked.png).

### 4.5 In-App Browser Usability & Spotlight Shielding
1. **Normal Content Access:**
   - Navigated to `https://web.snapchat.com/` in Anti-Brainrot's filtered in-app browser.
   - Browser rendered the web portal interface with active filtering header ("Filtering active (0 hidden)"). Any desktop/mobile web login and QR authentication prompt barriers were documented accurately without claims of authenticated feed bypassing.
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_snapchat_browser_normal.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_browser_normal.png).
2. **Short-Form Route Blocking:**
   - Navigated to `https://www.snapchat.com/spotlight` in the in-app browser.
   - `BlockedRouteShield` intercepted the route, displaying the full-screen modal: "Reels are blocked" / short-form shield with actions to "Open Matiks", "Continue in Filtered Browser", and "Exit to Home".
   - Screenshot Evidence: [`verification_evidence/screenshots/screen_physical_snapchat_browser_spotlight_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_browser_spotlight_blocked.png).

### 4.6 Five-Iteration Burst Interception Repeatability
Five consecutive cold launches were executed with "Redirect Distraction Apps" enabled:

| Iteration | Interception Latency | Resulting Focus | Screenshot Evidence | Result |
| :--- | :--- | :--- | :--- | :--- |
| **Attempt 1** | **0.98s** | `BlockingActivity` (t102) | [`snapchat_burst_iter_1.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/snapchat_burst_iter_1.png) | **PASS** |
| **Attempt 2** | **0.90s** | `BlockingActivity` (t102) | [`snapchat_burst_iter_2.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/snapchat_burst_iter_2.png) | **PASS** |
| **Attempt 3** | **0.97s** | `BlockingActivity` (t102) | [`snapchat_burst_iter_3.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/snapchat_burst_iter_3.png) | **PASS** |
| **Attempt 4** | **1.05s** | `BlockingActivity` (t102) | [`snapchat_burst_iter_4.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/snapchat_burst_iter_4.png) | **PASS** |
| **Attempt 5** | **0.94s** | `BlockingActivity` (t102) | [`snapchat_burst_iter_5.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/snapchat_burst_iter_5.png) | **PASS** |

**Repeatability Score: 5/5 (100% Interception, 0 Failures)**.

---

## 5. Scope Boundary & Hardware Scoping Disclosure

- **Hardware Scope:** All results in this report were observed, recorded, and verified strictly on a physical **Nothing Phone (1)** (Android 15, API 35, Build `V3.2-260206-1016`, Serial `P2228J001966`).
- **Platform Availability:**
  - **YouTube (`com.google.android.youtube`):** Officially installed, tested, and device-verified.
  - **Snapchat (`com.snapchat.android`):** Officially installed, tested, and device-verified.
  - **Facebook (`com.facebook.katana`):** Not installed on device; declared UNAVAILABLE / UNTESTED ON DEVICE.
- **Instagram:** Previously verified and documented in [`physical_device_instagram_demo_report.md`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/physical_device_instagram_demo_report.md).
- **Protected Folder Integrity:** The untracked directory `games or reading material/` remained untouched throughout the entire verification run.
