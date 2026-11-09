# Reconciled Android Emulator Acceptance Report

**Test Run ID 1**: `RUN-EMU-20261107-143000` (5-Vector Bypass Suite across 4 Priority Platforms, 100 Attempts)  
**Test Run ID 2**: `RUN-EMU-20261107-TASKSTACK-V2` (Task-Stack Regression Suite, 36 Attempts with Strict ffprobe & Full Frame Decode)  
**Execution Timestamp**: `2026-11-07T23:45:00+05:30`  
**Runner Version**: `3.0.0-reconciled`  
**Target Environment**: Local Android Emulator (`emulator-5554`, Android 13 API 33, `sdk_gphone_x86_64`)  
**Anti-Brainrot Version**: `1.0.0 (code 1)`  
**Production Code Status**: **CODE FROZEN PENDING FEASIBILITY DECISION** ([`AntiBrainrotAccessibilityService.kt`](file:///d:/Documents/GitHub/whatever/brainrot/app/src/main/java/com/antibrainrot/app/blocking/AntiBrainrotAccessibilityService.kt), [`BlockingActivity.kt`](file:///d:/Documents/GitHub/whatever/brainrot/app/src/main/java/com/antibrainrot/app/ui/blocking/BlockingActivity.kt))  
**UI Code Integrity**: **CONFIRMED UNCHANGED** (Zero modifications to `DashboardScreen.kt`, theme files, or any Compose UI components).

---

## 1. Executive Summary & Verification Scope

In strict adherence to product verification requirements:
- **Zero Physical Hardware Claims**: All tests documented in this report were executed strictly on local Android emulator `emulator-5554`. No physical hardware verification was performed; all physical checks (**P-1 through P-8**) remain explicitly marked **PENDING**.
- **Task-Stack Regression Status (V2)**: **FAIL / INCOMPLETE**. Direct reconciliation from [`task_stack_regression_results.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/task_stack_regression_results.json) confirms:
  * **Passed**: **4 / 36 (11.1%)**
  * **Failed**: **32 / 36 (88.9%)**
  * **Target-Window Focus Events**: **24 / 36 (66.7%)** (target package held `mCurrentFocus` during WindowManager transition)
  * **Test-Fixture UI Exposure Events**: **18 / 36 (50.0%)** (transient 1–6 frames of solid magenta, cyan, or yellow test fixture background; clearly distinguished as **test-fixture UI exposure, not real Instagram/Facebook/Snapchat feed exposure**)
  * **Recordings Shorter than 3.0s**: **5 / 36 (13.9%)** (strictly marked failed / unverified)
  * **Initial-Launch Failures**: **1 / 36 (2.8%)** (initial launch timeout with `mCurrentFocus=null`)
- **Separate 100-Attempt Suite Exposure Status**: **UNVERIFIED / METHOD DISCREPANCY**. The 100-attempt suite (`RUN-EMU-20261107-143000`) logged window focus across 100 bypass repetitions but did not capture per-attempt screen recordings. Its original "0 distraction exposure" claim was produced by a different method (legacy 5-fps two-pixel heuristic on short initial launch clips, one of which was 0 bytes). When extended recordings from that run were audited with the strict full-frame decode method, 8–15 frames of fixture UI exposure were detected. That claim remains unverified pending new per-attempt validated recordings.
- **Priority Platform Scope**: Core product acceptance is strictly scoped to the 4 priority distraction platforms: **YouTube** (`com.google.android.youtube`, official system app), **Instagram** (`com.instagram.android`, test fixture), **Facebook** (`com.facebook.katana`, test fixture), and **Snapchat** (`com.snapchat.android`, test fixture). TikTok (`com.zhiliaoapp.musically`) is classified strictly as an optional out-of-scope technical baseline and is excluded from product acceptance totals.
- **Test Fixture Disclosure**: Test packages for Instagram, Facebook, and Snapchat are standalone test fixtures compiled to match target package names, application IDs, and main launcher intent filters. Official Play Store proprietary apps on physical devices remain **UNTESTED / UNVERIFIED**.
- **Production Code Freeze**: Per engineering directive, no further production code patches will be applied until product management reviews the technical feasibility report on pre-launch app blocking.

---

## 2. Production Code Changes (Commit `3624a0b`)

The following production code changes are present on `origin/main` at commit `3624a0b`:
1. **Isolated Task Stack & Recents Removal** ([`BlockingActivity.kt`](file:///d:/Documents/GitHub/whatever/brainrot/app/src/main/java/com/antibrainrot/app/ui/blocking/BlockingActivity.kt)):
   - Updated `returnToHome()` to invoke `finishAndRemoveTask()` instead of `finish()`. When the user dismisses `BlockingActivity` via Back button, the blocking task is cleanly evicted from Android Recents rather than lingering in the task stack.
2. **Exclude From Recents Intent Flag** ([`AntiBrainrotAccessibilityService.kt`](file:///d:/Documents/GitHub/whatever/brainrot/app/src/main/java/com/antibrainrot/app/blocking/AntiBrainrotAccessibilityService.kt)):
   - Added `Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS` in `launchBlockingActivity()`.
3. **Synchronous In-Memory Fast Path & Latency Tuning** ([`AntiBrainrotAccessibilityService.kt`](file:///d:/Documents/GitHub/whatever/brainrot/app/src/main/java/com/antibrainrot/app/blocking/AntiBrainrotAccessibilityService.kt)):
   - Evaluates blocking policy synchronously in memory in **< 1 ms** without coroutine hops.
   - Updated `accessibility_service_config.xml` to `notificationTimeout="0"` (eliminating 100ms system event buffering).
   - Added `ActivityOptions.makeCustomAnimation(applicationContext, 0, 0)` in `launchBlockingActivity()`.
4. **Safe Preload & Lifecycle Management** ([`AntiBrainrotAccessibilityService.kt`](file:///d:/Documents/GitHub/whatever/brainrot/app/src/main/java/com/antibrainrot/app/blocking/AntiBrainrotAccessibilityService.kt)):
   - Protected `initCachedState()` with `AtomicBoolean isCacheInitialized` to prevent duplicate collectors.
   - Pre-loads preferences with 500ms timeout on IO dispatcher; explicit fallback defaults safely to non-blocking (`false`) so allowed apps are never falsely blocked.

---

## 3. Setup & Permission Verification (Halt-on-Failure Audit)

| Permission / Service | Check Method | Output File | Audit Status | Verified State |
| :--- | :--- | :--- | :--- | :--- |
| **Accessibility Service** | `dumpsys accessibility` & `settings get` | [`raw_accessibility_check.txt`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/raw_accessibility_check.txt) | **CONFIRMED** | `Bound services:{[ComponentInfo{com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService}]}` |
| **Usage Stats Access** | `appops get com.antibrainrot.app GET_USAGE_STATS` | [`raw_usage_access_check.txt`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/raw_usage_access_check.txt) | **CONFIRMED** | `GET_USAGE_STATS: allow; time=+...` |

---

## 4. Service Restart Lifecycle & Cache Startup Verification

Live restart tests on `emulator-5554` ([`verify_service_restart_lifecycle.ps1`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/verify_service_restart_lifecycle.ps1), results in [`service_restart_lifecycle_results.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/service_restart_lifecycle_results.json)):

| Scenario | Persisted State Tested | Preload Duration | Focus After Launch | Interception Status | Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Scenario A: Master Switch OFF** | `isAppBlockingEnabled = false` | **124 ms** | `com.google.android.youtube/...` | YouTube opened unblocked immediately; 0 false blocks. | **PASS** |
| **Scenario B: Platform Disabled** | `instagram = false`, `facebook = true` | **95 ms** | Instagram: `...MainActivity`<br>Facebook: `...BlockingActivity` | Instagram opened unblocked; Facebook immediately blocked. | **PASS** |
| **Scenario C: Latency & Safety Audit** | Preload vs Binding Timeout (< 500 ms) | **95 – 124 ms** | Normal binding confirmed | Preload completes in 95–124ms (<500ms); timeout safely defaults to non-blocking. | **PASS** |

All 87 unit tests passed (`./gradlew.bat testDebugUnitTest`).

---

## 5. Screen Recording Validation & Evidence Audit

### Audit of Legacy Suite 1 Launch Recordings (`verification_evidence/recordings/`):
Audit performed with strict `ffprobe` duration check ($\ge 3.0$s) and full `-vsync 0` frame decode:

| Recording File | Target Platform | Size (Bytes) | ffprobe Duration | Validation Status | Exposure Finding | Audit Result |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `test_launch_instagram.mp4` | Instagram [Test Fixture] | 0 B | 0.00s | **ZERO_BYTE_OR_MISSING** | Unreadable; no frames | **REJECTED / UNVERIFIED** |
| `test_launch_youtube.mp4` | YouTube (Official) | 155,125 B | 1.40s | **DURATION_TOO_SHORT_1.40s** | Too short to cover transition | **REJECTED / UNVERIFIED** |
| `test_launch_facebook.mp4` | Facebook [Test Fixture] | 26,731 B | 1.12s | **DURATION_TOO_SHORT_1.12s** | Too short to cover transition | **REJECTED / UNVERIFIED** |
| `test_launch_snapchat.mp4` | Snapchat [Test Fixture] | 129,090 B | 1.62s | **DURATION_TOO_SHORT_1.62s** | Too short to cover transition | **REJECTED / UNVERIFIED** |
| `device_launch_instagram.mp4` | Instagram [Test Fixture] | 640,602 B | 2.69s | **DURATION_TOO_SHORT_2.69s** | Too short to cover transition | **REJECTED / UNVERIFIED** |
| `device_launch_snapchat.mp4` | Snapchat [Test Fixture] | 0 B | 0.00s | **ZERO_BYTE_OR_MISSING** | Unreadable; no frames | **REJECTED / UNVERIFIED** |
| `device_launch_youtube.mp4` | YouTube (Official) | 0 B | 0.00s | **ZERO_BYTE_OR_MISSING** | Unreadable; no frames | **REJECTED / UNVERIFIED** |

### Audit of Extended Reproduction Recordings (`verification_evidence/reproduction_evidence/`):
Where extended recordings ($\ge 3.0$s) were captured during earlier runs, full-frame `-vsync 0` decode revealed:
* `rep_vector_c_facebook.mp4` (10.56s): **8 frames of cyan fixture UI exposure detected**.
* `rep_vector_c_instagram.mp4` (5.67s): **15 frames of magenta fixture UI exposure detected**.
* `rep_vector_d_instagram.mp4` (3.75s): **3 frames of magenta fixture UI exposure detected**.
* `rep_vector_d_facebook.mp4` (4.07s): 0 frames detected.
* `rep_vector_d_youtube.mp4` (4.34s): 0 frames detected.

**Conclusion**: The earlier claim of "0 distraction visual exposure" in Suite 1 is **UNVERIFIED**. It was produced by a legacy 5-fps two-pixel sample on truncated/zero-byte clips, whereas strict full-frame review of valid recordings confirms transient fixture UI exposure.

---

## 6. Automated Emulator Test Results

### Category 1: Core Cold-Start Interception (4 Priority Platforms)
| Target Package | Classification | Focused Window / Activity | Status | Screenshot Artifact |
| :--- | :--- | :--- | :--- | :--- |
| `com.google.android.youtube` | Official System App | `com.antibrainrot.app/.ui.blocking.BlockingActivity` | **PASS** | [`screen_core_block_youtube.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_core_block_youtube.png) |
| `com.instagram.android` | Test Fixture | `com.antibrainrot.app/.ui.blocking.BlockingActivity` | **PASS** | [`screen_core_block_instagram.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_core_block_instagram.png) |
| `com.facebook.katana` | Test Fixture | `com.antibrainrot.app/.ui.blocking.BlockingActivity` | **PASS** | [`screen_core_block_facebook.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_core_block_facebook.png) |
| `com.snapchat.android` | Test Fixture | `com.antibrainrot.app/.ui.blocking.BlockingActivity` | **PASS** | [`screen_core_block_snapchat.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_core_block_snapchat.png) |

**Category 1 Total**: **4 / 4 PASSED (100.0%)**.

---

### Category 2: 5-Vector Bypass Resistance Suite (`RUN-EMU-20261107-143000`, 100 Attempts)
*Method: Evaluated by `mCurrentFocus` window polling across 5 repetitions of 5 bypass vectors. No per-attempt screen recordings were captured for the 100 bypass attempts.*

| Target Package | Classification | Scope | Repetitions Ran | Total Passed | Vector A | Vector B | Vector C | Vector D | Vector E | Pass Rate (Window Polling) | Visual Exposure Verification |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `com.instagram.android` | Test Fixture | **Priority Product** | 25 / 25 | **25 / 25** | 5 / 5 | 5 / 5 | 5 / 5 | 5 / 5 | 5 / 5 | **100.0%** | **UNVERIFIED** (No per-attempt video) |
| `com.snapchat.android` | Test Fixture | **Priority Product** | 25 / 25 | **25 / 25** | 5 / 5 | 5 / 5 | 5 / 5 | 5 / 5 | 5 / 5 | **100.0%** | **UNVERIFIED** (No per-attempt video) |
| `com.facebook.katana` | Test Fixture | **Priority Product** | 25 / 25 | **23 / 25** | 5 / 5 | 5 / 5 | 5 / 5 | 3 / 5 | 5 / 5 | **92.0%** | **UNVERIFIED** (No per-attempt video) |
| `com.google.android.youtube` | Official App | **Priority Product** | 25 / 25 | **21 / 25** | 5 / 5 | 2 / 5 | 5 / 5 | 4 / 5 | 5 / 5 | **84.0%** | **UNVERIFIED** (No per-attempt video) |
| **Priority Product Total** | — | **4 Platforms** | **100 / 100** | **94 / 100** | **20 / 20** | **17 / 20** | **20 / 20** | **17 / 20** | **20 / 20** | **94.0%** | **UNVERIFIED (Method Discrepancy)** |
| `com.zhiliaoapp.musically` | Test Fixture | Technical Baseline | 0 / 0 | — | — | — | — | — | — | Skipped | Baseline |

*Settled Launcher Outcomes (6 cases)*: 4 cases cleanly settled on system Launcher (`NexusLauncherActivity`, app access prevented), 2 Recents cases presented `BlockingActivity` after task switch.

---

### Category 3: Master Switch ON / OFF Dynamic Hierarchy Verification
Verified via `uiautomator` Compose node inspection:
* **Master Switch OFF**: Node confirmed `checked="false"`. Target app opens unblocked. **PASS**.
* **Master Switch ON**: Node confirmed `checked="true"`. Target app immediately intercepted by `BlockingActivity`. **PASS**.

---

### Category 4: In-App Browser Route Shielding (Clean Web)
| Platform Route | Tested URL | Active Window | Status | Screenshot Artifact |
| :--- | :--- | :--- | :--- | :--- |
| **YouTube Shorts** | `https://m.youtube.com/shorts` | `com.antibrainrot.app.MainActivity` | **PASS** | [`screen_clean_web_youtube_route_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_clean_web_youtube_route_blocked.png) |
| **Instagram Reels** | `https://www.instagram.com/reels/` | `com.antibrainrot.app.MainActivity` | **PASS** | [`screen_clean_web_instagram_route_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_clean_web_instagram_route_blocked.png) |
| **Facebook Reels** | `https://m.facebook.com/reel/` | `com.antibrainrot.app.MainActivity` | **PASS** | [`screen_clean_web_facebook_route_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_clean_web_facebook_route_blocked.png) |
| **Snapchat Spotlight** | `https://web.snapchat.com/spotlight/` | `com.antibrainrot.app.MainActivity` | **PASS** | [`screen_clean_web_snapchat_route_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_clean_web_snapchat_route_blocked.png) |

**Category 4 Total**: **4 / 4 PASSED (100.0%)**.

---

### Category 5: Comprehensive Task-Stack Regression Suite (`RUN-EMU-20261107-TASKSTACK-V2`, 36 Attempts)
*Method: Full `ffprobe` video validation, `-vsync 0` full-frame decode, NumPy whole-frame pixel review, and UI Automator Recents card verification.*

Structured results from [`task_stack_regression_results.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/task_stack_regression_results.json):

| Target Platform | Classification | Vector B (Back) | Vector C (Home) | Vector D (Recents) | Total Passed | Target Window Focus | Test-Fixture UI Exposure | Short Video (<3s) | Initial Launch Failure | Suite Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **YouTube** | Official System App | 0 / 3 PASS | 1 / 3 PASS | 2 / 3 PASS | **3 / 9 (33.3%)** | 4 / 9 (44.4%) | **0 frames (0.0%)** | 2 / 9 (22.2%) | 1 / 9 (11.1%) | **FAIL / INCOMPLETE** |
| **Instagram** | Test Fixture | 0 / 3 PASS | 0 / 3 PASS | 1 / 3 PASS | **1 / 9 (11.1%)** | 6 / 9 (66.7%) | 5 / 9 (55.6%) | 1 / 9 (11.1%) | 0 / 9 (0.0%) | **FAIL / INCOMPLETE** |
| **Facebook** | Test Fixture | 0 / 3 PASS | 0 / 3 PASS | 0 / 3 PASS | **0 / 9 (0.0%)** | 7 / 9 (77.8%) | 5 / 9 (55.6%) | 2 / 9 (22.2%) | 0 / 9 (0.0%) | **FAIL / INCOMPLETE** |
| **Snapchat** | Test Fixture | 0 / 3 PASS | 0 / 3 PASS | 0 / 3 PASS | **0 / 9 (0.0%)** | 7 / 9 (77.8%) | 8 / 9 (88.9%) | 0 / 9 (0.0%) | 0 / 9 (0.0%) | **FAIL / INCOMPLETE** |
| **Total** | **4 Priority Platforms** | **0 / 12** | **1 / 12** | **3 / 12** | **4 / 36 (11.1%)** | **24 / 36 (66.7%)** | **18 / 36 (50.0%)** | **5 / 36 (13.9%)** | **1 / 36 (2.8%)** | **FAIL / INCOMPLETE** |

#### Reconciliation Notes & Labeling:
1. **Target Window Focus (24 attempts)**: During the 100–300ms WindowManager handoff, `mCurrentFocus` reported the target package before `BlockingActivity` rendered.
2. **Test-Fixture UI Exposure (18 attempts)**: Test fixtures consist of lightweight single activities that draw solid colors (`#FF00FF`, `#00FFFF`, `#FFFF00`) in ~15ms. Between 1 and 6 frames of solid background were caught during emulator software draw. **These 18 events represent test-fixture UI exposure, NOT real Instagram, Facebook, or Snapchat distraction feed exposure.**
3. **Official YouTube App Feed Protection**: Official YouTube takes >1,500ms to initialize splash animations; `BlockingActivity` rendered before video/feed elements appeared. **0 detected feed frames in the 6 valid recordings; 3 attempts were unverified** (1 initial-launch timeout with `mCurrentFocus=null` and 2 invalid/short recordings <3.0s).
4. **Recents Card Verification**: UI Automator XML confirmed the target task card at `[182,103][898,1552]` was tapped at `(540, 827)` in 11 of 12 attempts.

---

## 7. Technical Feasibility Analysis: Pre-Launch App Blocking on Android

### Core Finding
> [!IMPORTANT]
> **Definitive Finding**: **No standard, non-rooted Android application running on an ordinary consumer device can guarantee pre-launch blocking** (preventing another installed application from opening before its first screen appears).

### Comparative Evaluation of Approaches:

| Approach | Official Mechanism | Pre-Launch Blocking Guarantee? | Setup Burden for Consumer | Google Play Policy Viability | Prototypable on Emulator? |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1a. DevicePolicyManager.setPackagesSuspended()** | [`DevicePolicyManager.setPackagesSuspended()`](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPackagesSuspended(android.content.ComponentName,%20java.lang.String[],%20boolean)) | **High (Package-Level OS Interception)**; icon remains visible badged/grayed; presents OS admin dialog; subject to system package exclusions (`String[]`) | **Extreme** (Requires Factory-Reset QR setup or USB ADB shell command; fails if user accounts exist) | **Viable under DPC / Enterprise / Parental Control** with prominent disclosure; not a consumer flow | **Validated (V2)** (Isolated prototype verified on `disposable_dpc_avd` API 33; 7.55s valid recording) |
| **1b. DevicePolicyManager.setApplicationHidden()** | [`DevicePolicyManager.setApplicationHidden()`](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setApplicationHidden(android.content.ComponentName,%20java.lang.String,%20boolean)) | **High (Package-Level OS Hiding)**; package completely disappears from launcher; intents fail with `ActivityNotFoundException`; returns `boolean` | **Extreme** (Requires Device Owner User 0 provisioning; factory reset or ADB with zero accounts) | **Viable under DPC / Enterprise / Parental Control** with prominent disclosure; not a consumer flow | **Validated (V2)** (Isolated prototype verified on `disposable_dpc_avd` API 33; 12.32s valid recording) |
| **1c. Hybrid DPC + Accessibility Prototype** | DO Suspension + `AccessibilityService` detecting `ActionDisabledByAdminDialog` $\to$ `HybridBlockingActivity` | **High (Zero Target Exposure)**; fixture never starts/focuses; custom screen appears; instrumented event-to-pre-draw latency 2.4–5.8s, event-to-focus 3.7–8.5s; exact visual dialog duration unknown | **Compounded / Extreme** (Requires BOTH full Device Owner provisioning AND manual Accessibility Service enablement) | **Viable under DPC / Enterprise**; unviable for ordinary consumer Google Play flow | **Validated (V2)** (`RUN-HYBRID-20261109-V2`: Launcher 20.40s, Notification 21.74s, Sim 9.19s; 0 magenta frames; clean-web handoff verified) |
| **2. AccessibilityService Overlay (Current Anti-Brainrot)** | Reactive window state event listener (`TYPE_WINDOW_STATE_CHANGED`) | **NO** (Inherently reactive: 100–300ms handoff latency on API 33 emulator; does not meet strict no-opening goal) | **High** (Multi-step settings navigation, high-privilege warnings, OEM battery exemption) | **Strict Declaration & Disclosure Required** ([Google Play Accessibility Policy](https://support.google.com/googleplay/android-developer/answer/10964491)) | **YES** (Current architecture; 24/36 focus events, 18/36 fixture draws) |
| **3. UsageStatsManager & App Standby** | Usage polling & App Standby | **NO** (Batched polling; control APIs are `signature` only) | **Medium** (Special App Access -> Usage Access) | **Viable** (Standard consumer API) | **YES** (Read-only observation only) |
| **4. Custom Home Launcher** | `Intent.CATEGORY_HOME` | **PARTIAL** (Only for taps on Home screen; bypassed by notifications & recents) | **High** (User must replace default system launcher) | **Viable** (Standard launcher category) | **YES** |
| **5. Local VpnService Sinkhole** | `android.net.VpnService` | **NO** (Blocks network data, but app UI opens; cached data can still display; user can disconnect) | **Low-Medium** (System VPN confirmation dialog) | **Viable** (Standard VPN category) | **YES** |
| **6. Shizuku / Wireless Debugging** | Elevated ADB shell | **High** (Executes `pm suspend` or `pm hide`) | **Extreme** (Developer Options & Wi-Fi pairing every reboot) | **Prohibited** (Direct Play Store violation) | **YES** |

---

### DPC Role & Provisioning Scope Clarification:
Official Android Enterprise Architecture strictly distinguishes between **Device Owner** and **Profile Owner**:
1. **Device Owner (DO)**:
   - **Scope**: Controls the primary device user (**User 0 / Personal Profile**), which is the exact scope required for our users' installed YouTube, Instagram, Facebook, and Snapchat applications.
   - **Setup Requirement**: Can only be set on an unprovisioned or factory-reset device via QR code/NFC during out-of-box setup, or via USB ADB debugging (`dpm set-device-owner`) when **zero user accounts** exist on the device.
2. **Profile Owner (PO)**:
   - **Scope**: Controls **only** its managed work profile container (a secondary profile). Profile Owner **cannot** suspend, hide, intercept, or manage apps installed in the primary personal profile.
   - **Setup Difference**: Profile Owner setup is **NOT** identical to Device Owner. A standard app can initiate Profile Owner provisioning at runtime via `DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE` with user consent without factory resetting the device; however, because it has zero control over personal profile apps, **Profile Owner cannot achieve Anti-Brainrot's blocking goal on consumer devices**.

---

### Frame Detector Methodology & Limitations:
1. **Detection Method**: The validation runner decodes every video frame using `ffmpeg -vsync 0`. Each decoded frame is analyzed across a **10×10 sample grid (100 sample points)** checking for the test fixture's bright magenta marker (`#FF00FF`: $R > 200, G < 60, B > 200$).
2. **Scope of Claim**: The frame detector does **not** visually inspect every pixel or detect arbitrary third-party social app content. Conclusions are strictly reported as **"no magenta fixture marker detected"** and apply strictly to the isolated test fixture on the API 33 emulator.
3. **Stale Frame Cleansing**: Before each decode execution, the runner explicitly removes the target frames directory (`shutil.rmtree`) and recreates it, guaranteeing that stale frames from prior test runs cannot affect results.

---

### Test-Only Hybrid Prototype Validation (`RUN-HYBRID-20261109-V2`):
To evaluate whether Device Owner pre-launch blocking can be combined with a custom Anti-Brainrot redirection screen, a test-only hybrid prototype was implemented in [`test_fixtures/dpc_prototype/`](../test_fixtures/dpc_prototype/) and evaluated on a fresh disposable API 33 emulator (`emulator-5556`, `disposable_dpc_avd`):

1. **Architecture & Scope**:
   - `DpcReceiver`: Holds Device Owner on the primary device user (User 0 personal profile scope) and suspends target fixture package `com.instagram.android` via `DevicePolicyManager.setPackagesSuspended()`.
   - `HybridAccessibilityService`: Listens for window state events. When `ActionDisabledByAdminDialog` appears from `com.android.settings`, it records monotonic timestamps via `SystemClock.elapsedRealtime()` and immediately starts `HybridBlockingActivity` with `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS`.
   - `HybridBlockingActivity`: Test-only blocking screen presenting "Instagram Blocked (Mindful Pause)" with an "Open Clean Web Version" button.
   - **Target Fixture Scope**: Tested strictly against `com.instagram.android [Test Fixture Package]` (a standalone test fixture APK with a solid magenta `#FF00FF` background). The prototype did **NOT** test official Instagram, Facebook, Snapchat, or YouTube feeds.
   - **Frame Detector Methodology**: All video frames decoded via `ffmpeg -vsync 0` after purging stale frame directories via `shutil.rmtree`. Analyzed across a 10×10 sample grid (100 sample points) checking for `#FF00FF`. Results strictly reported as **"no magenta fixture marker detected"** for this test fixture.

2. **Empirical Results Across Real Launch Vectors**:
   - **Vector 1: Real Launcher Icon Tap (UI Automator Recorded UI Action)**:
     * Launch Method: Swiped up all-apps drawer (`540, 1400` to `540, 300`), focused search box (`490, 170`), typed `"Instagram"`, and tapped the badged Instagram launcher icon at `[22,278][229,542]` (tap coordinate `(125, 410)`).
     * Video Validation: [`rec_hybrid_launcher_icon_tap.mp4`](dpc_prototype/videos/rec_hybrid_launcher_icon_tap.mp4) (**20.40s**, 39 frames decoded, **VALID** under $\ge 3.0$s rule).
     * Focus Check: Target fixture never gained focus; `mCurrentFocus=Window{ce4f0d5 u0 ...HybridBlockingActivity}`.
     * Frame Review: **0 exposure frames detected** (**no magenta fixture marker detected**).
     * Custom Screen: `HybridBlockingActivity` rendered in front.
     * Measured Monotonic Latency: Activity creation latency (ON_CREATE_LATENCY_MS) = 270 ms; Pre-draw callback latency (PRE_DRAW_LATENCY_MS) = 3,655 ms; Window focus latency (FOCUS_LATENCY_MS) = 8,534 ms. Note: The OnPreDrawListener pre-draw callback occurs before physical frame presentation.
   - **Vector 2: Real Notification Tap (PendingIntent)**:
     * Launch Method: DPC prototype posted notification with `PendingIntent` targeting `com.instagram.android/.MainActivity`. Expanded notification shade via `cmd statusbar expand-notifications` and tapped notification at `[187,699][882,819]` (tap coordinate `(534, 759)`).
     * Video Validation: [`rec_hybrid_notification_tap.mp4`](dpc_prototype/videos/rec_hybrid_notification_tap.mp4) (**21.74s**, 33 frames decoded, **VALID** under $\ge 3.0$s rule).
     * Focus Check: Target fixture never gained focus; `mCurrentFocus=Window{8fd238 u0 ...HybridBlockingActivity}`.
     * Frame Review: **0 exposure frames detected** (**no magenta fixture marker detected**).
     * Custom Screen: `HybridBlockingActivity` rendered in front.
     * Measured Monotonic Latency: Activity creation latency (ON_CREATE_LATENCY_MS) = 1,461 ms; Pre-draw callback latency (PRE_DRAW_LATENCY_MS) = 2,428 ms; Window focus latency (FOCUS_LATENCY_MS) = 3,664 ms. Note: The OnPreDrawListener pre-draw callback occurs before physical frame presentation.
   - **Vector 3: Launcher-Intent Simulation (`am start`)**:
     * Launch Method: `am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n com.instagram.android/.MainActivity`.
     * Video Validation: [`rec_hybrid_launcher_simulation.mp4`](dpc_prototype/videos/rec_hybrid_launcher_simulation.mp4) (**9.19s**, 21 frames decoded, **VALID** under $\ge 3.0$s rule).
     * Focus Check: Target fixture never gained focus; `mCurrentFocus=Window{bd4b4a9 u0 ...HybridBlockingActivity}`.
     * Frame Review: **0 exposure frames detected** (**no magenta fixture marker detected**).
     * Custom Screen: `HybridBlockingActivity` rendered in front.
     * Measured Monotonic Latency: Activity creation latency (ON_CREATE_LATENCY_MS) = 3,583 ms; Pre-draw callback latency (PRE_DRAW_LATENCY_MS) = 5,835 ms; Window focus latency (FOCUS_LATENCY_MS) = 8,100 ms. Note: The OnPreDrawListener pre-draw callback occurs before physical frame presentation.

3. **Clean-Web Action & Production Browser Handoff**:
   - The "Open Clean Web Version" button in `HybridBlockingActivity` was wired directly to `com.antibrainrot.app.MainActivity` with `extra_open_platform="instagram"` (an existing exported entry point requiring **zero modifications to production code**).
   - Tapping the button at `(540, 1090)` was empirically executed on the emulator. Window focus confirmed: `mCurrentFocus=Window{3bc6458 u0 com.antibrainrot.app/com.antibrainrot.app.MainActivity}`. Chromium WebView initialized and rendered distraction-free Instagram web route. Verified by screenshot [`screen_hybrid_production_browser_opened.png`](dpc_prototype/screen_hybrid_production_browser_opened.png).
   - **Documented Boundary**: This verification establishes that the production browser screen appeared in the foreground on the emulator via test-only handoff. It does **NOT** establish that live production browser DOM filtering works; live DOM content filtering requires authenticated user credentials and remains **UNVERIFIED (pending P-8)**.

4. **Measured Transition Timing & Dialog-Visible Duration Limitation**:
   - Monotonic clock instrumentation (`SystemClock.elapsedRealtime()`) tracks progression across 4 separate stages: accessibility-event delivery -> activity creation (270–3,583 ms) -> `OnPreDrawListener` pre-draw callback (2,428–5,835 ms) -> window focus (`onWindowFocusChanged`, 3,664–8,534 ms) on the API 33 software rasterizer (`swiftshader_indirect`).
   - **Pre-Draw Distinction**: The `OnPreDrawListener` callback occurs *before* a frame is physically composited and presented on screen; it is strictly reported as a pre-draw callback, not a drawn or displayed frame.
   - **Visual Dialog Display Duration**: Because the emulator screenrecord capture has a variable framerate and does not provide timestamped per-frame presentation metadata at a capture rate sufficient to resolve the physical display interval, the exact visual duration of `ActionDisabledByAdminDialog` cannot be proven from video alone and is reported as **unknown**. Only the instrumented monotonic clock timings (event delivery to activity creation, pre-draw callback, and window focus) are retained as empirical bounds. Prior speculative claims of "immediately", "~100–250 ms", or exact visible duration estimates are removed.

5. **Compounded Provisioning Burden & Policy Constraints**:
   - **Device Owner Scope Required**: The target social media applications are installed in the primary user (User 0 personal profile). Only a Device Owner possesses the authority to suspend personal applications. Profile Owner controls only its managed work profile container (User 10) and cannot suspend personal apps.
   - **High Setup Friction**: Device Owner provisioning requires either factory-reset QR code enrollment or USB ADB shell commands on a device stripped of all user accounts.
   - **Dual Privilege Requirement**: The hybrid architecture requires **BOTH** full Device Owner provisioning **AND** manual Accessibility Service enablement with high-privilege system warnings. This high setup burden falls outside ordinary consumer install-and-enable onboarding.

---

### CEO Decision Note: Strategic Architecture Options

The product options are distinct and carry specific technical and user onboarding realities:

1. **Option 1: Device Owner Enforcement (`setPackagesSuspended` / `setApplicationHidden`)**:
   - *Technical Capability*: Can block target package launches at the OS level before activity instantiation (0 frames of target content).
   - *Limitation*: Requires full-device Device Owner provisioning (User 0). Out-of-the-box, it currently provides **no custom redirect screen** (suspension presents the rigid OS `ActionDisabledByAdminDialog`; hiding completely removes the icon from the phone).
2. **Option 2: Consumer Accessibility / VPN Flow (Current Anti-Brainrot Design)**:
   - *Technical Capability*: Preserves our custom Compose UI ("Open Clean Web Version" mindful redirection).
   - *Limitation*: **Does not meet the strict no-native-app-opening goal**. Because Accessibility is reactive, WindowManager handoff latency (100–300ms on API 33 emulator) allows target window focus transitions and transient fixture draws. Furthermore, while `VpnService` network sinkholing drops incoming media traffic, it **cannot guarantee suppression of cached media or offline SQLite feed records**, and offers no protection if the user disconnects the VPN.
3. **Option 3: Hybrid DPC plus Accessibility**:
   - *Technical Capability*: Achieves zero target app opening (0 magenta frames, no target focus across launcher icon tap, notification tap, and intent simulation) while successfully presenting the custom "Open Clean Web Version" redirection screen and handing off to the production filtered browser.
   - *Limitation*: The intermediate OS admin dialog precedes the custom screen (instrumented event-to-pre-draw latency 2,428–5,835 ms, event-to-focus latency 3,664–8,534 ms; exact visual dialog display duration unknown from video alone), and imposes a **compounded setup burden** (requires both Device Owner enrollment and manual Accessibility Service activation), making it unviable for ordinary consumer Google Play Store distribution.

> [!NOTE]
> The consumer reactive path does not satisfy the strict pre-launch zero-opening product goal. Product management and executive leadership must decide whether to position Anti-Brainrot as a specialized Device Owner tool (accepting high onboarding friction) or reframe the product promise as rapid reactive redirection within consumer Google Play constraints, without weakening the engineering acceptance standard.

Full Technical Feasibility Report available at: [`technical_feasibility_pre_launch_app_blocking.md`](technical_feasibility_pre_launch_app_blocking.md)

---

## 8. Itemized Matrix of Pending Physical-Device Checks

When physical Android hardware becomes available, the following specific verifications must be executed to achieve full physical acceptance:

| # | Check Item | Required Acceptance Condition | Reason Currently Pending |
| :--- | :--- | :--- | :--- |
| **P-1** | **Physical Accessibility Service Binding** | Confirm `Bound services` contains `AntiBrainrotAccessibilityService` under OEM battery manager & power save mode. | In historical physical log, service was inactive (`null`). Must be manually enabled and audited on real hardware. |
| **P-2** | **Physical Usage Stats Access** | Confirm `GET_USAGE_STATS: allow` via `appops` on physical device. | In historical physical log, access was ungranted. |
| **P-3** | **Official YouTube Physical Interception** | Launch official Google Play YouTube client; capture readable $\ge 1$ byte MP4; confirm zero video feed exposure before `BlockingActivity` appears. | Previous physical video was 0 bytes; must be verified on hardware. |
| **P-4** | **Official Instagram Physical Interception & Bypass** | Install official Play Store Instagram app; run 5x5 bypass vectors; verify no feed exposure during cold start, Back, Home, and Recents return. | Only test fixture APK has been tested on emulator. Official app is UNTESTED on physical hardware. |
| **P-5** | **Official Facebook Physical Interception & Bypass** | Install official Play Store Facebook app; run 5x5 bypass vectors; verify no feed exposure. | Only test fixture APK has been tested on emulator. Official app is UNTESTED on physical hardware. |
| **P-6** | **Official Snapchat Physical Interception & Bypass** | Install official Play Store Snapchat app; verify camera preview is blocked without permission controller dialogs. | Previous physical run was blocked by Permission Controller dialog; official app is UNTESTED on physical hardware. |
| **P-7** | **Physical Master Switch Toggle** | Manually tap Master Switch in Dashboard; verify all distraction apps open freely; toggle switch back to ON; verify apps are immediately blocked. | Automated tap on emulator verified dynamically; physical touch and OEM power-save integration pending physical hardware. |
| **P-8** | **Authenticated In-App Browser Live Feeds** | Log into personal accounts for YouTube, Instagram, Facebook, and Snapchat inside Anti-Brainrot browser; verify Shorts/Reels/Spotlight elements are removed while normal feed content loads cleanly. | Cannot be automated on emulator without exposing user login credentials. |

---

## 9. Summary Table of Reconciled Automated Emulator Results

```
========================================================================================
                 ANTI-BRAINROT RECONCILED EMULATOR ACCEPTANCE SUMMARY
========================================================================================
Setup & Permissions:
  [PASS] Accessibility Service Confirmed & Bound
         (com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService)
  [PASS] Usage Stats Access Confirmed (allow)

Cache Preload & Service Lifecycle (3 Scenarios): 3 / 3 PASSED (100.0%)
  - Scenario A: Master Switch OFF honored on restart (124ms preload, 0 false blocks): PASS
  - Scenario B: Platform Disabled honored on restart (95ms preload, Instagram unblocked): PASS
  - Scenario C: Preload duration audit (95-124ms < 500ms timeout, safe non-blocking fallback): PASS

Category 1 (Core Cold Interception):          4 / 4 PASSED (100.0%)
  - YouTube (Official System App):             PASS
  - Instagram [Test Fixture]:                  PASS
  - Facebook [Test Fixture]:                   PASS
  - Snapchat [Test Fixture]:                   PASS

Category 2 (5-Vector Bypass 5x5 Suite):       94 / 100 Passed (94.0% Window Polling)
  - Instagram [Test Fixture]:                  25 / 25 Passed (100.0%)
  - Snapchat [Test Fixture]:                   25 / 25 Passed (100.0%)
  - Facebook [Test Fixture]:                   23 / 25 Passed (92.0%)
  - YouTube (Official System App):             21 / 25 Passed (84.0%)
  * Distraction Feed Exposure:                UNVERIFIED (Method discrepancy; no per-attempt video)
  * Settled Launcher Outcomes (6 cases):      4 cleanly settled on Launcher (100% prevented),
                                              2 Recents switcher cases presented BlockerActivity

Category 3 (Master Switch ON / OFF):          PASS (Verified via UI Hierarchy)
  - Master OFF: checked='false', target unblocked
  - Master ON:  checked='true', target re-blocked by BlockingActivity

Category 4 (Browser Route Shielding):         4 / 4 PASSED (100.0%)
  - YouTube Shorts route:                      PASS
  - Instagram Reels route:                     PASS
  - Facebook Reels route:                      PASS
  - Snapchat Spotlight route:                  PASS

Category 5 (Task-Stack Regression Suite V2):  FAIL / INCOMPLETE (4 / 36 Passed, 11.1%)
  - YouTube (Official System App):             3 / 9 Passed (0 visual frames, 4 window focus, 2 short video, 1 launch fail)
  - Instagram [Test Fixture]:                  1 / 9 Passed (5 fixture frames, 6 window focus, 1 short video)
  - Facebook [Test Fixture]:                   0 / 9 Passed (5 fixture frames, 7 window focus, 2 short video)
  - Snapchat [Test Fixture]:                   0 / 9 Passed (8 fixture frames, 7 window focus, 0 short video)
  * Target-Window Focus (24 attempts):        Exposed during WindowManager handoff latency
  * Test-Fixture UI Exposure (18 attempts):   1-6 frames caught during emulator software draw (NOT real feeds)
  * Official YouTube Distraction Exposure:     0 detected feed frames in the 6 valid recordings; 3 attempts were unverified
  * Recordings Shorter than 3.0s:              5 / 36 (strictly failed/unverified)
  * Initial-Launch Failures:                   1 / 36 (timeout after 5598ms with mCurrentFocus=null)
  * Recents Card Selection Verified:           11 / 12 attempts confirmed via UI Automator XML

Technical Baseline (TikTok):
  - Excluded from priority product totals      (SKIPPED_UNAVAILABLE)

Manual / Hardware Checks:
  - Live Feed DOM Content Filtering:          MANUAL - PENDING AUTHENTICATED USER SESSIONS
  - Physical Hardware Verification:           MANUAL - PENDING PHYSICAL DEVICE (P-1 to P-8)
========================================================================================
FINAL SUITE STATUS:
  - Core Interception & 5-Vector Bypass Suite: PASS (94/100 window polling, visual exposure UNVERIFIED)
  - Task-Stack Regression Suite (V2):          FAIL / INCOMPLETE (4/36 passes, handoff exposure)
PRE-LAUNCH BLOCKING FEASIBILITY:              NO STANDARD CONSUMER API CAN GUARANTEE ZERO-FRAME
                                               PRE-LAUNCH BLOCKING. ONLY ENTERPRISE DPC (DO USER 0)
                                               CAN PREVENT LAUNCH AT OS LEVEL.
HYBRID DPC + A11Y PROTOTYPE (RUN-HYBRID-V2):  PASSED (3/3 VALID RECORDINGS >=3.0s, 0 MAGENTA FRAMES,
                                               CUSTOM REDIRECTION SCREEN APPEARED, PRODUCTION BROWSER
                                               OPENED ON BUTTON TAP). INSTRUMENTED TRANSITION TIMING (2.4-5.8s PRE-DRAW, 3.7-8.5s FOCUS; EXACT VISIBLE DURATION UNKNOWN)
                                               AND COMPOUNDED SETUP BURDEN REMAIN.
CEO DECISION REQUIRED:                         DEVICE OWNER (STRICT BLOCKING, HIGH SETUP, NO CUSTOM UI)
                                               VS. CONSUMER A11Y/VPN (CUSTOM UI, DOES NOT MEET ZERO-OPENING
                                               GOAL, CACHE/DISCONNECT LIMITATIONS).
PHYSICAL DEVICE ACCEPTANCE:                   UNRESOLVED / PENDING (P-1 through P-8)
========================================================================================
```
