# Technical Feasibility Report: Pre-Launch App Blocking on Android

**Date**: 2026-11-08  
**Author**: Anti-Brainrot Engineering Team  
**Context**: Technical feasibility and OS architecture evaluation of pre-launch app blocking capabilities following `RUN-EMU-20261107-TASKSTACK-V2` results (4/36 passed, 24 window focus events, 18 fixture UI exposure events) and DPC prototype validation on Android 13 API 33.  
**Source Authorities**:
- [Android Developers - `DevicePolicyManager.setPackagesSuspended`](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPackagesSuspended(android.content.ComponentName,%20java.lang.String[],%20boolean))
- [Android Developers - `DevicePolicyManager.setApplicationHidden`](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setApplicationHidden(android.content.ComponentName,%20java.lang.String,%20boolean))
- [Android Developers - DPC Security & App Suspension Guidance](https://developer.android.com/work/dpc/security)
- [Google Play Policy Center - Accessibility API Policy](https://support.google.com/googleplay/android-developer/answer/10964491)
- [Android Developers - `AccessibilityService`](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService)
- [Android Developers - `UsageStatsManager`](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
- [Android Developers - `VpnService`](https://developer.android.com/reference/android/net/VpnService)

---

## 1. Executive Summary

> [!IMPORTANT]
> **Core Architectural Finding**: **No standard, unprivileged Android application distributed to ordinary consumers can guarantee pre-launch blocking** (preventing another installed application from opening before its first screen or window appears).

Under Android's process lifecycle and security architecture:
1. `ActivityTaskManagerService` (ATMS) and `WindowManagerService` (WMS) handle activity launches internally within `system_server`.
2. There are **zero public, unprivileged synchronous hooks** for a third-party app to intercept, pause, or abort Intent dispatch of another installed package *before* the target process or window is initialized.
3. The only standard Android platform mechanisms capable of preventing an activity from starting and rendering its first frame are **`DevicePolicyManager.setPackagesSuspended()`** and **`DevicePolicyManager.setApplicationHidden()`**. However, both APIs are strictly constrained by Enterprise Device Policy Controller (DPC) roles (Device Owner / Profile Owner), return explicit failure statuses/exclusions, and require provisioning that cannot be completed through ordinary consumer app store onboarding.
4. Furthermore, **neither DPC API provides Anti-Brainrot's custom Compose UI ("Open Clean Web Version" redirection flow)**. `setPackagesSuspended()` renders the OS system admin dialog (`ActionDisabledByAdminDialog`), while `setApplicationHidden()` completely removes the app icon with zero UI.

---

## 2. Comparative Matrix of Candidate Approaches

| Approach | Android OS Mechanism | Pre-Launch Blocking Capability | User Setup & Provisioning Burden | Google Play Distribution & Policy Status | Emulator Validation Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1a. DevicePolicyManager.setPackagesSuspended()** | Enterprise MDM / DPC API (DO User 0) | **High (Package-Level OS Interception)**; app icon remains visible badged/grayed; presents OS admin dialog; subject to system package exclusions | **Extreme** (Requires Factory-Reset QR setup or USB ADB shell command; fails if user accounts exist) | **Permitted under DPC / Enterprise / Parental Control** with strict disclosure; not an ordinary consumer flow | **Validated (V2)** (RUN-DPC-20261108-V2 on `disposable_dpc_avd` API 33; 7.55s valid recording) |
| **1b. DevicePolicyManager.setApplicationHidden()** | Enterprise MDM / DPC API (DO User 0) | **High (Package-Level OS Hiding)**; package completely disappears from launcher; intents fail with `ActivityNotFoundException`; no dialog | **Extreme** (Identical to 1a: Requires Device Owner provisioning) | **Permitted under DPC / Enterprise / Parental Control** with strict disclosure; not an ordinary consumer flow | **Validated (V2)** (RUN-DPC-20261108-V2 on `disposable_dpc_avd` API 33; 12.32s valid recording) |
| **1c. Hybrid DPC plus Accessibility** | Enterprise MDM (DO User 0) + AccessibilityService | **High (Zero Target App Opening)**: 0 fixture frames, no target focus; presents custom screen ("Open Clean Web Version"); brief OS dialog flash (~100–250ms) | **Extreme + High** (Compounded burden: requires BOTH full Device Owner provisioning AND manual Accessibility Service enablement) | **Unviable for Consumer Distribution**: High friction and dual privilege barriers preclude ordinary Google Play adoption | **Validated (RUN-HYBRID-20261109-V1)** (3.64s launcher, 18.10s non-launcher valid recordings, 0 magenta frames, custom screen presented) |
| **2. AccessibilityService Overlay (Current Anti-Brainrot)** | Reactive window state event listener (`TYPE_WINDOW_STATE_CHANGED`) | **None (Inherently Reactive)**: 100–300ms handoff latency exposes window focus and transient lightweight draws | **Moderate** (Manual navigation: Settings -> Accessibility -> Installed apps -> Enable) | **Permitted with Justification**: Requires declaration, prominent in-app disclosure, affirmative consent | **Validated** (Evaluated in V2 suite: 24/36 window focus events, 18/36 fixture draws) |
| **3. UsageStatsManager Polling** | Usage events polling (`ACTIVITY_RESUMED`) | **None**: Batched retrospective polling with multi-second latency; control APIs are `signature` only | **Moderate** (Special App Access $\to$ Usage Access) | **Permitted** (Standard consumer API) | **Evaluated** (Read-only polling only) |
| **4. Custom Default Launcher** | `Intent.CATEGORY_HOME` replacement | **Partial (Tap Origin Only)**: Taps on launcher home/drawer intercepted; bypassed by Recents, notifications, deep links | **High** (User must replace default system launcher) | **Permitted** (Standard launcher category) | **Evaluated** (Architecturally bypassable) |
| **5. Local VpnService Sinkhole** | `android.net.VpnService` network packet drop | **None (Network Only)**: Stops feed and media traffic; app window and cached UI still render | **Low-Moderate** (System VPN confirmation dialog) | **Permitted** (Standard VPN category) | **Evaluated** (Effective for data, ineffective for window isolation) |
| **6. Shizuku / Wireless Debugging Daemon** | Elevated local ADB shell via pairing | **High**: Invokes shell `pm suspend` or `pm hide` | **Extreme** (Developer Options, Wireless Debugging, Wi-Fi pairing every boot) | **Prohibited** (Direct Play Store violation) | **Evaluated** (Unviable for consumer distribution) |

---

## 3. Deep-Dive on Evaluated Approaches

### Approach 1: Privileged Enterprise DPC Mechanisms

Android provides two distinct APIs within `DevicePolicyManager` capable of pre-launch app blocking: `setPackagesSuspended()` and `setApplicationHidden()`. Both require elevated Device Policy Controller (DPC) privileges.

* **Official Documentation**:
  - [DevicePolicyManager.setPackagesSuspended](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPackagesSuspended(android.content.ComponentName,%20java.lang.String[],%20boolean))
  - [DevicePolicyManager.setApplicationHidden](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setApplicationHidden(android.content.ComponentName,%20java.lang.String,%20boolean))
  - [Android DPC Security Guidelines](https://developer.android.com/work/dpc/security)

#### 1A. `DevicePolicyManager.setPackagesSuspended()`

- **Method Signature**:
  ```java
  public String[] setPackagesSuspended(ComponentName admin, String[] packageNames, boolean suspended)
  ```
- **Return Value**: Returns `String[]` containing the package names whose state **could not be suspended**. It is not unconditionally guaranteed to suspend all packages.
- **Un-suspendable Packages**: Android enforces platform restrictions on which packages can be suspended. According to AOSP and official DPC documentation:
  - The package containing the active Device Admin itself cannot be suspended.
  - Critical system packages cannot be suspended: the active default dialer / emergency call handler, the active package installer / verifier, system UI / framework components, and certain critical OEM carrier services. If passed to `setPackagesSuspended()`, these packages remain active and are returned in the failure array.
- **Launcher Visibility & State**: The application icon **remains visible** in the launcher grid and app drawer, badged with a grayed-out "paused" icon. Querying activities via `cmd package query-activities` confirms the launcher activity is still registered (1 activity).
- **Launch Rejection & System UI**: When the user taps the badged icon or an intent is dispatched (e.g. via `am start` or `monkey`), the Android framework intercepts the request in `ActivityTaskManagerService` and immediately displays the system **`ActionDisabledByAdminDialog`** (`com.android.settings.enterprise.ActionDisabledByAdminDialog`). The target activity is never instantiated, and 0 feed frames are rendered.
- **Restoration**: Calling `setPackagesSuspended(admin, pkgs, false)` instantly removes the badge and restores normal launchability without reinstallation.

#### 1B. `DevicePolicyManager.setApplicationHidden()`

- **Method Signature**:
  ```java
  public boolean setApplicationHidden(ComponentName admin, String packageName, boolean hidden)
  ```
- **Return Value**: Returns `boolean` (`true` if the package state was successfully changed, `false` otherwise).
- **Launcher Visibility & State**: The application package is **completely hidden / removed** from the launcher grid and app drawer. Querying activities via `cmd package query-activities --components -a android.intent.action.MAIN -c android.intent.category.LAUNCHER` confirms **0 activities** found for the package.
- **Launch Rejection & System UI**:
  - **Zero dialog is presented** to the user.
  - Launching via `monkey` aborts immediately with: `** No activities found to run, monkey aborted.`
  - Launching via `am start` fails with: `Error type 3: Activity class {...} does not exist.` (`ActivityNotFoundException`).
  - The foreground window remains untouched on the launcher (`com.google.android.apps.nexuslauncher.NexusLauncherActivity`).
  - The target activity is never instantiated, and 0 feed frames are rendered.
- **Restoration**: Calling `setApplicationHidden(admin, pkg, false)` immediately restores the package to the launcher, re-registers its activities, and enables normal launches.

#### 1C. Direct Comparison: Suspension vs. Hiding

| Dimension | `setPackagesSuspended()` | `setApplicationHidden()` |
| :--- | :--- | :--- |
| **Launcher Visibility** | Visible (grayed out with pause badge) | Completely removed from launcher and app drawer |
| **Launch Rejection UI** | System Dialog (`ActionDisabledByAdminDialog`) | No dialog (Fails as non-existent activity) |
| **Zero-Frame Pre-Launch** | **YES** (OS intercepts before activity creation) | **YES** (OS treats package as unavailable) |
| **Anti-Brainrot Clean Web Flow** | **NO** (Displays system dialog with "OK" button only) | **NO** (App icon disappears; no interaction hook) |
| **Restoration** | Instant via `setPackagesSuspended(..., false)` | Instant via `setApplicationHidden(..., false)` |
| **Role Required** | Device Owner (User 0 / personal profile scope) | Device Owner (User 0 / personal profile scope) |
| **Setup Barrier** | Factory-Reset QR or USB ADB (Zero accounts allowed) | Factory-Reset QR or USB ADB (Zero accounts allowed) |

#### 1D. UX & Product Architecture Incompatibility: Why DPC Does Not Fulfill Anti-Brainrot's Mission

A critical product finding from our empirical validation is that **neither DPC API supports Anti-Brainrot's core user experience**:
1. **The Core Anti-Brainrot Flow**: When a user attempts to open Instagram, Facebook, Snapchat, or YouTube, Anti-Brainrot's purpose is not merely to block access rigidly, but to provide a **calm, mindful interruption** presenting the custom Compose UI with actionable choices:
   - "Breathe & Refocus"
   - **"Open Clean Web Version"** (redirecting into Anti-Brainrot's built-in distraction-free WebView where short-form feeds, reels, and shorts shelves are stripped via CSS/DOM filtering while preserving useful messages, search, and direct posts).
2. **Failure of `setPackagesSuspended()`**: The OS intercepts the tap at the system server level and displays the rigid Android `ActionDisabledByAdminDialog` ("Can't open app / Action disabled by admin") with an "OK" button. Anti-Brainrot application code is never invoked, meaning the user is never offered the clean web alternative.
3. **Failure of `setApplicationHidden()`**: The app icon disappears entirely from the phone. The user cannot tap the app, cannot trigger Anti-Brainrot, and cannot be directed to the clean web view unless Anti-Brainrot creates custom fake launcher shortcuts for every protected platform.
4. **Architectural Conclusion**: While both DPC APIs technically achieve zero-frame pre-launch blocking, they convert Anti-Brainrot into a rigid MDM enterprise policy enforcement tool rather than an empowering digital wellbeing assistant.

#### 1E. Consumer Provisioning Burden & Policy Constraints: Device Owner vs. Profile Owner

Android enforces a strict architectural division between **Device Owner** (DO) and **Profile Owner** (PO):
1. **Device Owner Scope (Required for Consumer Social Apps)**:
   - Device Owner controls the **primary device user (User 0)**. This is the exact scope where ordinary users install consumer social media applications: YouTube, Instagram, Facebook, and Snapchat.
   - Only a Device Owner possesses the OS authority to suspend (`setPackagesSuspended`) or hide (`setApplicationHidden`) applications running in the personal profile (User 0).
   - **Provisioning Barrier**: Device Owner status cannot be granted at runtime through a standard permissions dialog or settings switch. It requires either:
     * **Out-of-Box Experience (OOBE) Enrollment**: On a factory-reset or brand-new device, tapping the welcome screen 6 times to trigger QR code provisioning or tapping an NFC admin tag.
     * **USB Debugging Provisioning**: Connecting the phone to a PC via USB ADB and executing:
       ```bash
       adb shell dpm set-device-owner com.antibrainrot.dpcprototype/.DpcReceiver
       ```
     * **Zero-Accounts Precondition**: Setting a Device Owner via ADB fails with `IllegalStateException` if **any** user accounts (Google, email, WhatsApp, etc.) are already registered on the device. All accounts must be completely removed prior to provisioning.
2. **Profile Owner Scope (Managed Work Profile)**:
   - Profile Owner controls only its own managed work profile container (a distinct secondary Android user ID, e.g. User 10).
   - Profile Owner setup can be initiated at runtime via Intent without factory resetting the device. However, **Profile Owner authority is strictly partitioned to the managed profile and does NOT give control over the same apps installed in the personal profile (User 0)**.
   - Consequently, Profile Owner cannot be used to block the user's primary personal social media apps. Profile Owner setup is neither identical to nor interchangeable with Device Owner provisioning.
3. **Consumer Classification**: Because Device Owner provisioning requires either factory-reset QR enrollment or USB ADB shell commands on a device stripped of all accounts, it **cannot be described or deployed as an ordinary consumer onboarding flow**. It is viable only for dedicated enterprise/parental managed hardware or specialized technical users.

#### 1F. Empirical Validation on Disposable API 33 Emulator (`RUN-DPC-20261108-V2`)

To validate both mechanisms safely without disturbing production code or the primary emulator (`emulator-5554`), an isolated prototype was implemented in [`test_fixtures/dpc_prototype/`](../test_fixtures/dpc_prototype/) and tested on a disposable AVD (`emulator-5556`, Android 13 API 33, `disposable_dpc_avd`).

- **Test Run ID**: `RUN-DPC-20261108-V2` (preserving earlier `RUN-DPC-20261108-V1` evidence in [`dpc_prototype/videos_v1/`](dpc_prototype/videos_v1/) and [`dpc_prototype/frames_v1/`](dpc_prototype/frames_v1/)).
- **Target Package & Fixture Disclosure**: Tested strictly against `com.instagram.android [Test Fixture Package]` (a standalone test fixture APK with a solid magenta `#FF00FF` background). The prototype did **NOT** test the official Instagram app. Official Instagram, Facebook, and Snapchat physical-app behavior remains **UNTESTED / UNVERIFIED**.
- **Frame Detector Methodology & Limitations**:
  - The validation runner decodes every video frame using `ffmpeg -vsync 0`.
  - Stale PNG frames from prior test runs are explicitly purged via `shutil.rmtree` prior to decoding.
  - The detector inspects a 10×10 sample grid (100 sample coordinates uniformly distributed across image width and height) for the test fixture's exact magenta marker color (`#FF00FF`). It does not inspect every pixel or detect arbitrary feed content.
  - Exposure conclusions are strictly reported as "no magenta fixture marker detected" and are strictly limited to the test fixture APK on the emulator.
- **Security Architecture & ADB Shell Verification**:
  - The prototype command interface (`DpcCommandActivity`) is declared in `AndroidManifest.xml` with `android:permission="android.permission.DUMP"`, which requires `signatureOrSystem` or shell UID 2000, preventing ordinary third-party applications from invoking privileged command intents.
  - Authorized ADB shell invocations (UID 2000) are gated by dynamic token verification (`/data/local/tmp/dpc_auth_token.txt`).
  - Verification verified that an ADB shell invocation with an invalid token was rejected (`AUTH_STATUS: REJECTED_INVALID_TOKEN`), while an authorized ADB shell invocation with the valid token succeeded (`AUTH_STATUS: VERIFIED_TOKEN_OK`).
- **Suspension Results (`setPackagesSuspended`)**:
  - `setPackagesSuspended(..., true)`: `dpm_returned_failed_list: []`, `is_package_suspended: true`.
  - Launcher query: 1 activity registered (visible, badged with gray pause icon).
  - Launch attempt via `monkey`: OS displayed system `ActionDisabledByAdminDialog`.
  - Video review: [`rec_suspended_launch.mp4`](dpc_prototype/videos/rec_suspended_launch.mp4) (**7.55s**, 21 frames decoded via `ffmpeg -vsync 0`), **0 target exposure frames detected** (**VALID** under $\ge 3.0$s rule).
  - Screenshot: [`screen_dpc_suspended_launch_attempt.png`](dpc_prototype/screen_dpc_suspended_launch_attempt.png).
  - `setPackagesSuspended(..., false)`: restored normal launch, focus returned to `com.instagram.android.MainActivity`, 19 frames recorded in [`rec_unsuspended_launch.mp4`](dpc_prototype/videos/rec_unsuspended_launch.mp4) (**5.17s**, **VALID**), verified by screenshot [`screen_dpc_unsuspended_launch.png`](dpc_prototype/screen_dpc_unsuspended_launch.png) (1,684,495 magenta pixels).
- **Hiding Results (`setApplicationHidden`)**:
  - `setApplicationHidden(..., true)`: `dpm_returned_boolean: true`, `is_package_hidden: true`.
  - Launcher query: **0 activities registered** (completely removed from launcher and app drawer).
  - Launch attempt: foreground window remained on launcher/NotificationShade with zero dialog presented.
  - Package hidden state and launch rejection independently established by command/API evidence:
    * `monkey -p com.instagram.android ...` aborted with: `** No activities found to run, monkey aborted.` (exit code 252).
    * `am start -n com.instagram.android/.MainActivity` failed with: `Error type 3: Activity class {com.instagram.android/com.instagram.android.MainActivity} does not exist.` (`ActivityNotFoundException`).
  - Video review: [`rec_hidden_launch.mp4`](dpc_prototype/videos/rec_hidden_launch.mp4) (**12.32s**, 16 frames decoded via `ffmpeg -vsync 0`), **0 target exposure frames detected** (**VALID** under $\ge 3.0$s rule).
  - Screenshot: [`screen_dpc_hidden_launch_attempt.png`](dpc_prototype/screen_dpc_hidden_launch_attempt.png).
  - `setApplicationHidden(..., false)`: restored package to launcher (1 activity registered), launched successfully with focus on `com.instagram.android.MainActivity`, 16 frames recorded in [`rec_unhidden_launch.mp4`](dpc_prototype/videos/rec_unhidden_launch.mp4) (**6.73s**, **VALID**), verified by screenshot [`screen_dpc_unhidden_launch.png`](dpc_prototype/screen_dpc_unhidden_launch.png).
- **Prior Run V1 Audit (Under Strict $\ge 3.0$s Rule)**:
  - `rec_suspended_launch.mp4`: 4.60s (VALID, 0 exposure frames)
  - `rec_unsuspended_launch.mp4`: 2.38s (UNVERIFIED under 3.0s rule, duration < 3.0s)
  - `rec_hidden_launch.mp4`: 0.00s (UNVERIFIED under 3.0s rule, 1 frame)
  - `rec_unhidden_launch.mp4`: 2.08s (UNVERIFIED under 3.0s rule, duration < 3.0s)
  - Archived in [`dpc_prototype/videos_v1/`](dpc_prototype/videos_v1/), [`dpc_prototype/frames_v1/`](dpc_prototype/frames_v1/), and [`dpc_prototype/dpc_prototype_validation_results_v1.json`](dpc_prototype/dpc_prototype_validation_results_v1.json).
- **Structured Validation Report**: Complete empirical data recorded in [`dpc_prototype/dpc_prototype_validation_results.json`](dpc_prototype/dpc_prototype_validation_results.json).

#### 1G. Empirical Validation of Hybrid DPC + Accessibility Prototype (`RUN-HYBRID-20261109-V1`)

To test whether the enterprise Device Owner suspension mechanism could be combined with a custom "Open Clean Web Version" redirection screen, an isolated hybrid prototype was implemented and validated on disposable emulator `emulator-5556` (`disposable_dpc_avd`, API 33):

1. **Hybrid Architecture**:
   - The target package (`com.instagram.android [Test Fixture Package]`) is suspended via Device Owner (`setPackagesSuspended([com.instagram.android], true)`).
   - When the user taps the app icon or dispatches an intent, Android's `ActivityTaskManagerService` intercepts the launch and raises `ActionDisabledByAdminDialog` (`com.android.settings.enterprise.ActionDisabledByAdminDialog`).
   - A dedicated test-only `HybridAccessibilityService` listens for `TYPE_WINDOW_STATE_CHANGED`. Upon detecting `ActionDisabledByAdminDialog`, it immediately launches `HybridBlockingActivity` with `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_NO_ANIMATION`.
   - `HybridBlockingActivity` displays Anti-Brainrot's custom mindful interruption UI: "Instagram Blocked (Mindful Pause)", a primary button "Open Clean Web Version", and a secondary button "Return to Home".
2. **Empirical Results (`RUN-HYBRID-20261109-V1`)**:
   - **Path 1: Launcher Attempt** (`NexusLauncherActivity` tap simulated via `am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n com.instagram.android/.MainActivity`):
     * Video: [`rec_hybrid_launcher_launch.mp4`](dpc_prototype/videos/rec_hybrid_launcher_launch.mp4) (**3.64s**, 13 frames decoded via `ffmpeg -vsync 0`, **VALID** under $\ge 3.0$s rule).
     * Foreground Window: Settled on `Window{93989d6 u0 com.antibrainrot.dpcprototype/com.antibrainrot.dpcprototype.HybridBlockingActivity}`. Target focus: `false`.
     * Marker Exposure: **0 frames detected** (no magenta fixture marker detected in 10×10 sample grid).
     * Custom Redirection Screen: **true** (Mindful pause screen with "Open Clean Web Version" displayed).
   - **Path 2: Non-Launcher Attempt** (direct background/notification intent simulated via `am start -n com.instagram.android/.MainActivity`):
     * Video: [`rec_hybrid_non_launcher_launch.mp4`](dpc_prototype/videos/rec_hybrid_non_launcher_launch.mp4) (**18.10s**, 26 frames decoded via `ffmpeg -vsync 0`, **VALID** under $\ge 3.0$s rule).
     * Foreground Window: Settled on `Window{7865745 u0 com.antibrainrot.dpcprototype/com.antibrainrot.dpcprototype.HybridBlockingActivity}`. Target focus: `false`.
     * Marker Exposure: **0 frames detected** (no magenta fixture marker detected in 10×10 sample grid).
     * Custom Redirection Screen: **true** (Mindful pause screen displayed).
   - **Custom UI Button Interaction**:
     * Tap at (540, 1050) clicked "Open Clean Web Version", verified by system log: `Open Clean Web Version clicked for com.instagram.android`.
     * UI updated cleanly to: `Opening Distraction-Free Web Version...` (verified by screenshot: [`screen_hybrid_clean_web_clicked.png`](dpc_prototype/screen_hybrid_clean_web_clicked.png)).
   - **Restoration**: Calling `setPackagesSuspended(..., false)` restored the fixture package to normal launchability. Full empirical results saved in [`dpc_prototype/hybrid_prototype_validation_results.json`](dpc_prototype/hybrid_prototype_validation_results.json).
3. **Observed Intermediate UI Artifact**:
   - Because `HybridAccessibilityService` must observe the window transition event of `ActionDisabledByAdminDialog`, the system admin dialog is displayed momentarily (~100–250ms) before `HybridBlockingActivity` brings itself to the front.
   - While the target app never opens (0 magenta frames), the user briefly perceives an intermediate system dialog flash before reaching the mindful pause screen.
4. **Compounded Setup Burden**:
   - The hybrid approach requires **BOTH** full Device Owner provisioning (factory reset or ADB with zero accounts) **AND** manual Accessibility Service enablement with high-privilege system warnings.
   - This dual requirement combines the highest onboarding friction of both architectures and cannot be deployed to ordinary consumer Google Play Store users.

---

### Approach 2: `AccessibilityService` Reactive Interception (Current Anti-Brainrot Design)

* **Official Source**: [Android Developers - `AccessibilityService`](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService)

#### Why Pre-Launch Interception is Architecturally Impossible
1. **Asynchronous Notification Delivery**:
   - ATMS resolves the target package intent, spawns or warms the process, initializes the window via WMS, and updates `mCurrentFocus` *before* the accessibility event is delivered to the service.
   - The Accessibility framework receives notification of a window change *after* the OS has committed the transition.
2. **WindowManager Handoff Delay**:
   - The service processes the event in <1ms (in-memory state checks) and calls `startActivity(BlockingActivity)` with `FLAG_ACTIVITY_NEW_TASK`.
   - However, the Android WindowManager requires 50–150ms on physical devices and 100–300ms on software-rasterized emulators (`swiftshader_indirect`) to pause the target window, instantiate `BlockingActivity`, perform measure/layout, and draw the blocking view hierarchy.
3. **Observed Failure Modes (`RUN-EMU-20261107-TASKSTACK-V2`)**:
   - **Target Window Focus (24 / 36 attempts)**: The target package was captured in `mCurrentFocus` during the handoff interval.
   - **Test-Fixture UI Exposure (18 / 36 attempts)**: Lightweight test fixtures draw their initial frame in ~15ms, exposing 1 to 6 frames before `BlockingActivity` reaches the front.
   - **YouTube Official App**: Because YouTube's splash screen takes >1,500ms to initialize feed views, **0 detected feed frames were found in the 6 valid recordings (3 attempts were unverified due to timeout or short clips <3.0s)**.

#### Google Play Policy: Capability vs. Policy Distinction
- **Android OS Capability**: Any app declaring `android.permission.BIND_ACCESSIBILITY_SERVICE` can function as an accessibility service once enabled by the user in system settings.
- **Google Play Store Policy**:
  - The Google Play Accessibility API Policy ([Accessibility API Policy](https://support.google.com/googleplay/android-developer/answer/10964491)) does **not** restrict the API strictly to disability tools.
  - Non-disability applications are permitted provided they have a **legitimate, documented justification** (e.g., parental controls, enterprise management, digital wellbeing/app management).
  - To be compliant, non-disability apps must satisfy rigorous requirements:
    1. **Prominent Disclosure**: An in-app disclosure must appear prior to directing the user to the Accessibility settings screen, detailing exactly what data is accessed and why.
    2. **Affirmative Consent**: Must obtain explicit user opt-in (cannot be bundled with general Terms of Service).
    3. **Permitted Use Cases**: Must not engage in unauthorized remote control, keylogging, or selling data.
    4. **Scrutiny**: Apps using the Accessibility API for non-disability purposes undergo intensive manual review and face high risk of policy rejection or enforcement action if disclosure or scope is deemed insufficient.

---

### Approach 3: `UsageStatsManager` & App Standby Buckets

* **Official Source**: [Android Developers - `UsageStatsManager`](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
* **Mechanics**: Reads historical app usage events via `queryEvents()` with `android.permission.PACKAGE_USAGE_STATS`.
* **Why It Fails**:
  - `UsageStatsManager` is strictly an observational, retrospective API. It provides no synchronous hook to intercept or cancel activity launches.
  - Modifying standby buckets via `setAppStandbyBucket()` requires `android.permission.CHANGE_APP_IDLE_STATE`, a `signature|privileged` permission reserved strictly for pre-installed OEM system apps (e.g., Google Digital Wellbeing).

---

### Approach 4: Custom Home Launcher (`Intent.CATEGORY_HOME`)

* **Official Source**: [Android Developers - Home Activities](https://developer.android.com/guide/topics/manifest/category-element#home)
* **Mechanics**: Anti-Brainrot replaces the default system home app.
* **Why It Fails**:
  - It only controls tap events originating directly from the launcher grid or app drawer.
  - Any launch initiated via:
    1. Recents overview switcher,
    2. Push notifications,
    3. Google Assistant / voice intents,
    4. Deep links from web browsers or messaging apps,
    bypasses the custom launcher entirely and launches the target application unblocked.

---

### Approach 5: Local `VpnService` Network Sinkhole

* **Official Source**: [Android Developers - `VpnService`](https://developer.android.com/reference/android/net/VpnService)
* **Mechanics**: Creates a local dummy TUN interface that intercepts and drops DNS and TCP traffic to target domains (`instagram.com`, `youtube.com`, `facebook.com`, `snapchat.com`).
* **Capability & Limitation**:
  - **Capability**: 100% effective at blocking incoming network data (reels, shorts, feed refreshes).
  - **Limitation**: Does not prevent the application window from opening. The app will open, render cached content, or display an offline UI. It does not fulfill window-level pre-launch blocking.

---

## 4. CEO Decision Note: Strategic Architecture Options

The product options are distinct and carry specific technical and user onboarding realities:

1. **Option 1: Device Owner Enforcement (`setPackagesSuspended` / `setApplicationHidden`)**:
   - *Technical Capability*: Can block target package launches at the OS level before activity instantiation (0 frames of target content).
   - *Limitation*: Requires full-device Device Owner provisioning (User 0). Out-of-the-box, it currently provides **no custom redirect screen** (suspension presents the rigid OS `ActionDisabledByAdminDialog`; hiding completely removes the icon from the phone).
2. **Option 2: Consumer Accessibility / VPN Flow (Current Anti-Brainrot Design)**:
   - *Technical Capability*: Preserves our custom Compose UI ("Open Clean Web Version" mindful redirection).
   - *Limitation*: **Does not meet the strict no-native-app-opening goal**. Because Accessibility is reactive, WindowManager handoff latency (100–300ms on API 33 emulator) allows target window focus transitions and transient fixture draws. Furthermore, while `VpnService` network sinkholing drops incoming media traffic, it **cannot guarantee suppression of cached media or offline SQLite feed records**, and offers no protection if the user disconnects the VPN.
3. **Option 3: Hybrid DPC plus Accessibility**:
   - *Technical Capability*: Achieves zero target app opening (0 magenta frames, no target focus) while successfully presenting the custom "Open Clean Web Version" redirection screen.
   - *Limitation*: Exhibits a brief intermediate OS admin dialog flash (~100–250ms) before the custom screen renders, and imposes a **compounded setup burden** (requires both Device Owner enrollment and manual Accessibility Service activation), making it unviable for ordinary consumer Google Play Store distribution.

> [!NOTE]
> The consumer reactive path does not satisfy the strict pre-launch zero-opening product goal. Product management and executive leadership must decide whether to position Anti-Brainrot as a specialized Device Owner tool (accepting high onboarding friction) or reframe the product promise as rapid reactive redirection within consumer Google Play constraints, without weakening the engineering acceptance standard.

---

*Report References*:
1. [setPackagesSuspended API](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPackagesSuspended(android.content.ComponentName,%20java.lang.String[],%20boolean))
2. [setApplicationHidden API](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setApplicationHidden(android.content.ComponentName,%20java.lang.String,%20boolean))
3. [Android DPC Security Guidelines](https://developer.android.com/work/dpc/security)
4. [Google Play Accessibility API Policy](https://support.google.com/googleplay/android-developer/answer/10964491)
5. [AOSP DevicePolicyManagerService Implementation](https://cs.android.com/android/platform/superproject/+/master:frameworks/base/services/devicepolicy/java/com/android/server/devicepolicy/DevicePolicyManagerService.java)
