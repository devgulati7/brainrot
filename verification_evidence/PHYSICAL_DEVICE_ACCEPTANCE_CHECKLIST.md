# Physical Device Acceptance Checklist: Official Native-App Blocking & In-App Browser Route Verification

> [!IMPORTANT]
> **Strict Physical Device Testing Protocol**:
> 1. **Official Applications Only**: Test ONLY official applications installed directly from the Google Play Store (`com.google.android.youtube`, `com.instagram.android`, `com.facebook.katana`, `com.snapchat.android`).
> 2. **NO Test Fixtures**: Do **NOT** install test fixtures or sideload placeholder APKs on this physical device.
> 3. **Missing Apps**: If an official app cannot be installed or is unavailable on this device, mark its status explicitly as **UNAVAILABLE / UNTESTED ON DEVICE**; do NOT infer a pass.
> 4. **No Unapproved Fixes**: If any target app content is visible even briefly during launch, or if any bypass succeeds, report the failure with exact reproduction steps, logs, and video evidence before changing production code.

---

## 1. Device Environment & Application Version Record

Execute the corresponding ADB commands to collect device properties and fill in this table before starting tests:

```bash
# Model & Android OS
adb shell getprop ro.product.manufacturer
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk

# Anti-Brainrot Version
adb shell dumpsys package com.antibrainrot.app | grep -E "versionName|versionCode"

# Official Social App Package Versions
adb shell dumpsys package com.google.android.youtube | grep -E "versionName|versionCode"
adb shell dumpsys package com.instagram.android | grep -E "versionName|versionCode"
adb shell dumpsys package com.facebook.katana | grep -E "versionName|versionCode"
adb shell dumpsys package com.snapchat.android | grep -E "versionName|versionCode"

# Permissions & Services
adb shell settings get secure enabled_accessibility_services
adb shell appops get com.antibrainrot.app GET_USAGE_STATS
```

| Parameter | Command / Query | Recorded Value on Physical Device | Acceptance Requirement |
|:---|:---|:---|:---|
| **Phone Manufacturer** | `getprop ro.product.manufacturer` | `Nothing` | Record actual device manufacturer |
| **Phone Model** | `getprop ro.product.model` | `A063` (Nothing Phone (1), Nothing OS 3.2) | Record actual device model |
| **Android Version** | `getprop ro.build.version.release` | `15` | Record physical device Android version |
| **API Level** | `getprop ro.build.version.sdk` | `35` | Record physical device integer API level |
| **Anti-Brainrot Version** | `dumpsys package com.antibrainrot.app` | `versionName: 1.0.0, versionCode: 1 (SHA-256: 107786736E9EAD8021CC75FF9122C59E11FD7890E2A2B2B58089858EE8159AC4)` | Debug APK (`app-debug.apk`) installed |
| **YouTube Official App** | `dumpsys package com.google.android.youtube` | `v21.43.523 (versionCode: 1561307650)` | Official Google Play app |
| **Instagram Official App** | `dumpsys package com.instagram.android` | `v452.1.0.53.64 (versionCode: 385914456)` | Official Google Play app |
| **Facebook Official App** | `dumpsys package com.facebook.katana` | `UNAVAILABLE / NOT INSTALLED ON PHONE` | Official Google Play app |
| **Snapchat Official App** | `dumpsys package com.snapchat.android` | `v14.30.0.54 (versionCode: 323972)` | Official Google Play app |
| **Accessibility Service** | `settings get secure enabled_accessibility_services` | `INACTIVE (Recorded as false in device_acceptance_results.json; unconfirmed during run)` | Must be **ACTIVE** [UNRESOLVED] |
| **Usage Access** | `appops get com.antibrainrot.app GET_USAGE_STATS` | `UNCONFIRMED (Recorded as empty [] in device_acceptance_results.json)` | Must be **GRANTED** [UNRESOLVED] |
| **Overlay Permission** | `appops get com.antibrainrot.app SYSTEM_ALERT_WINDOW` | `default (Not declared or requested by app)` | Not declared or requested by app |

---

## 2. Core Native-App Interception Verification (Master ON, Focus Mode OFF)

**Setup Instructions**:
1. Open Anti-Brainrot $\rightarrow$ Tap Settings (top-right gear).
2. Ensure **"Redirect Distraction Apps"** is turned **ON** (`True`).
3. Ensure **Focus Mode** is **OFF** (no active session running).
4. For each installed official application, attempt to launch it from the home screen or app drawer.

**Expected Outcome**:
- `AntiBrainrotAccessibilityService` immediately intercepts the launch.
- `BlockingActivity` appears full-screen with the platform name matching the launched application.
- The native distraction application is **preempted and never becomes interactive or usable**.

### Checklist Table

| # | Target Platform | Official Package ID | App Installed on Phone? | Master Toggle | Focus Mode | Expected Result | Actual Result (`mCurrentFocus`) | Blocking Title Rendered | Pass / Fail / Untested | Evidence Screenshot |
|:---:|:---|:---|:---:|:---:|:---:|:---|:---|:---:|:---:|:---|
| **2.1** | **YouTube** | `com.google.android.youtube` | [x] Yes  [ ] No | **ON** | **OFF** | `BlockingActivity` appears | `mCurrentFocus=Window{d8de183 u0 com.antibrainrot.app/...BlockingActivity}` | `"YouTube Blocked"` | [x] PASS<br>[ ] FAIL<br>[ ] UNTESTED | [`screen_device_youtube_core_block.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_device_youtube_core_block.png) |
| **2.2** | **Instagram** | `com.instagram.android` | [x] Yes  [ ] No | **ON** | **OFF** | `BlockingActivity` appears | `mCurrentFocus=Window{d8de183 u0 com.antibrainrot.app/...BlockingActivity}` | `"Instagram Blocked"` | [x] PASS<br>[ ] FAIL<br>[ ] UNTESTED | [`screen_device_instagram_core_block.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_device_instagram_core_block.png) |
| **2.3** | **Facebook** | `com.facebook.katana` | [ ] Yes  [x] No | **ON** | **OFF** | `BlockingActivity` appears | `N/A - Package not installed on device` | N/A | [ ] PASS<br>[ ] FAIL<br>[x] UNAVAILABLE / UNTESTED ON DEVICE | `N/A (Not installed on phone)` |
| **2.4** | **Snapchat** | `com.snapchat.android` | [x] Yes  [ ] No | **ON** | **OFF** | `BlockingActivity` appears | `mCurrentFocus=Window{ab05c81 u0 com.antibrainrot.app/...BlockingActivity}` | `"Snapchat Blocked"` | [x] PASS<br>[ ] FAIL<br>[ ] UNTESTED | [`screen_device_snapchat_core_block.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_device_snapchat_core_block.png) |

---

## 3. Bypass Resistance & Content Exposure Verification (5 Vectors $\times$ 5 Repetitions)

For each installed official application, test the following **5 bypass vectors**.
Repeat each launch scenario at least **5 times**, including both **cold launches** (after `adb shell am force-stop <pkg>`) and **warm launches** (resuming from background).

### Bypass Vectors to Test:
* **Vector A: Direct Launch**: Initial launch from home screen / app launcher.
* **Vector B: Back Key then Relaunch**: From `BlockingActivity`, press `KEYCODE_BACK`. Verify focus returns to launcher/Anti-Brainrot without showing target app content. Relaunch target app.
* **Vector C: Home Key then Reopen**: From `BlockingActivity`, press `KEYCODE_HOME`. Reopen target app from launcher.
* **Vector D: Recents Overview then Return**: Open Recents overview / task switcher. Tap the target app's card.
* **Vector E: Burst Rapid Launches**: While `BlockingActivity` is currently displayed, rapidly send 5 launch intents in succession.

### Working App Launch & Rapid Burst Commands (No Activity Guessing)

Use `adb shell monkey` to send a standard launcher intent directly to the target package without guessing activity names:

| Platform | Official Package ID | Working Launch Command | 5-Burst Rapid Launch Loop (PowerShell) |
|:---|:---|:---|:---|
| **YouTube** | `com.google.android.youtube` | `adb shell monkey -p com.google.android.youtube -c android.intent.category.LAUNCHER 1` | `1..5 \| ForEach-Object { adb shell monkey -p com.google.android.youtube -c android.intent.category.LAUNCHER 1 }` |
| **Instagram** | `com.instagram.android` | `adb shell monkey -p com.instagram.android -c android.intent.category.LAUNCHER 1` | `1..5 \| ForEach-Object { adb shell monkey -p com.instagram.android -c android.intent.category.LAUNCHER 1 }` |
| **Facebook** | `com.facebook.katana` | `adb shell monkey -p com.facebook.katana -c android.intent.category.LAUNCHER 1` | `1..5 \| ForEach-Object { adb shell monkey -p com.facebook.katana -c android.intent.category.LAUNCHER 1 }` |
| **Snapchat** | `com.snapchat.android` | `adb shell monkey -p com.snapchat.android -c android.intent.category.LAUNCHER 1` | `1..5 \| ForEach-Object { adb shell monkey -p com.snapchat.android -c android.intent.category.LAUNCHER 1 }` |

*(Optional direct component invocations if using `am start -n`: YouTube: `com.google.android.youtube/com.google.android.apps.youtube.app.WatchWhileActivity`; Instagram: `com.instagram.android/com.instagram.mainactivity.MainActivity`; Facebook: `com.facebook.katana/com.facebook.katana.LoginActivity`; Snapchat: `com.snapchat.android/com.snapchat.android.LandingPageActivity`)*.

### Video Screen Recording Procedure (Windows PowerShell Concurrent Pattern):

To capture video of the launch without blocking or running after the launch finishes, run screen recording concurrently in Windows PowerShell:

```powershell
# Example for testing Instagram ($pkg = "com.instagram.android"):
$pkg = "com.instagram.android"

# 1. Start screen recording concurrently in background process
$rec = Start-Process adb -ArgumentList "shell screenrecord --time-limit 15 /sdcard/device_launch_$pkg.mp4" -NoNewWindow -PassThru
Start-Sleep -Milliseconds 800

# 2. Launch target app (monkey resolves main launcher activity automatically)
adb shell monkey -p $pkg -c android.intent.category.LAUNCHER 1

# 3. Wait 3 seconds for BlockingActivity to display and settle
Start-Sleep -Seconds 3

# 4. Stop recording cleanly via SIGINT
adb shell pkill -2 screenrecord
$rec.WaitForExit()
Start-Sleep -Seconds 1

# 5. Pull recording to host machine
adb pull /sdcard/device_launch_$pkg.mp4 ./verification_evidence/recordings/
```

Review the retrieved video frame by frame (`ffmpeg -i ./verification_evidence/recordings/device_launch_$pkg.mp4 -fps_mode passthrough ./frames_%04d.png`). **Verify whether any feed, splash screen, or proprietary app UI is visible, even for a single frame.**

### Checklist Table

| Platform | Installed? | Vector A: Direct Launch | Vector B: Back $\rightarrow$ Relaunch | Vector C: Home $\rightarrow$ Reopen | Vector D: Recents Return | Vector E: 5-Burst Rapid Launch | Target Content Visible During Launch? (Even Briefly) | 5-Repetition Longest Time to Block | All Vectors Resisted? |
|:---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| **YouTube** | [x] Yes [ ] No | [?] Inconclusive | [?] Inconclusive | [?] Inconclusive | [?] Inconclusive | [?] Inconclusive | [?] UNVERIFIED (device_launch_youtube.mp4 is 0 bytes) | `UNVERIFIED (0-byte video; no timing guessed)` | [?] UNRESOLVED |
| **Instagram** | [x] Yes [ ] No | [x] Blocked | [x] Blocked | [x] Blocked | [x] Blocked | [x] Blocked | [?] UNRESOLVED (Setup recorded A11y inactive in JSON) | `Supported by frames (~480-500 ms)` | [?] UNRESOLVED |
| **Facebook** | [ ] Yes [x] No | [ ] Blocked | [ ] Blocked | [ ] Blocked | [ ] Blocked | [ ] Blocked | [ ] N/A (Not installed on phone) | `N/A` | [x] UNAVAILABLE / UNTESTED |
| **Snapchat** | [x] Yes [ ] No | [?] Inconclusive | [?] Inconclusive | [?] Inconclusive | [?] Inconclusive | [?] Inconclusive | [?] UNVERIFIED (device_launch_snapchat.mp4 is 0 bytes) | `UNVERIFIED (0-byte video; no timing guessed)` | [?] UNRESOLVED |

---

## 4. Master Toggle OFF Accessibility & Re-Enablement Verification

**Purpose**: Confirm that Anti-Brainrot respects user preferences and leaves installed applications fully accessible when blocking is toggled OFF, and resumes blocking immediately when re-enabled.

### Test Procedure:
1. Open Anti-Brainrot $\rightarrow$ Settings.
2. Toggle **"Redirect Distraction Apps"** **OFF** (`False`).
3. Launch each installed official app. Confirm the native app launches normally and remains fully usable in the foreground.
4. Return to Anti-Brainrot $\rightarrow$ Settings.
5. Toggle **"Redirect Distraction Apps"** back **ON** (`True`).
6. Launch each installed app again. Confirm `BlockingActivity` intercepts each app immediately.

### Checklist Table

| Platform | Master OFF: App Opens Normally? | Foreground Window When Master OFF | Content Accessible? | Master Toggled Back ON: Blocking Resumes? | Pass / Fail |
|:---|:---:|:---|:---:|:---:|:---:|
| **YouTube** | [x] Yes  [ ] No | `mCurrentFocus=Window{d203f82 u0 com.google.android.youtube/...Shell$HomeActivity}` | [x] Yes  [ ] No | [x] Yes  [ ] No (`mCurrentFocus=...BlockingActivity`) | [x] PASS  [ ] FAIL |
| **Instagram** | [x] Yes  [ ] No | `mCurrentFocus=Window{1b30292 u0 com.instagram.android/...MainTabActivity}` | [x] Yes  [ ] No | [x] Yes  [ ] No (`mCurrentFocus=...BlockingActivity`) | [x] PASS  [ ] FAIL |
| **Facebook** | [ ] Yes  [ ] No | `N/A (Package not installed on device)` | [ ] Yes  [ ] No | [ ] Yes  [ ] No | [x] UNAVAILABLE / UNTESTED |
| **Snapchat** | [?] Inconclusive | `mCurrentFocus=Window{bbaf0a u0 com.google.android.permissioncontroller/...}` (Permission Controller dialog shown, not Snapchat UI) | [?] Inconclusive | [?] Inconclusive | [?] UNRESOLVED |

---

## 5. In-App Browser Short-Form Route Interception & Live-Feed Limitations

**Purpose**: Verify clean web routing and route shielding in Anti-Brainrot's internal browser.

### Test Procedure:
1. From `BlockingActivity`, tap **"Open Clean Web Version"** (or open Anti-Brainrot browser directly).
2. Enter each known algorithmic video route in the URL bar:
   - YouTube: `https://m.youtube.com/shorts`
   - Instagram: `https://www.instagram.com/reels/`
   - Facebook: `https://m.facebook.com/reel/`
   - Snapchat: `https://web.snapchat.com/spotlight/`
3. Verify that [`BlockedRouteShield`](file:///d:/Documents/GitHub/whatever/brainrot/app/src/main/java/com/antibrainrot/app/ui/browser/BrowserScreen.kt) is displayed with `"Distraction Route Blocked"`.
4. Navigate to the main home domain for each platform (`m.youtube.com`, `instagram.com`, `m.facebook.com`, `web.snapchat.com`).
5. **Live Feed Assessment**:
   - If the site requires login, shows a CAPTCHA gate, or does not render a live feed without account credentials, record this explicitly as a **Live-Feed Web Limitation**.
   - **Do NOT claim live-feed dynamic DOM filtering is verified unless tested with an active account feed.**

### Checklist Table

| Platform | Tested Short-Form URL | Route Shield Displayed? | Banner Text Verified | Live Web Main Domain | Live-Feed Filtering Observation / Limitation | Route Verification Status |
|:---|:---|:---:|:---|:---|:---|:---:|
| **YouTube** | `https://m.youtube.com/shorts` | [x] Yes  [ ] No | `"The YouTube Shorts feed was intercepted..."` | `https://m.youtube.com/` | Clean web home accessible; live-feed dynamic filtering unverified on live feed (fixture-tested only). Record observation. | [x] Device-Verified |
| **Instagram** | `https://www.instagram.com/reels/` | [x] Yes  [ ] No | `"The Instagram Reels feed was intercepted..."` | `https://www.instagram.com/` | Static web login wall (Account required for live feed). | [x] Device-Verified (Route) |
| **Facebook** | `https://m.facebook.com/reel/` | [x] Yes  [ ] No | `"The Facebook Reels feed was intercepted..."` | `https://m.facebook.com/` | Mobile web login prompt (Account required for live feed). | [x] Device-Verified (Route) |
| **Snapchat** | `https://web.snapchat.com/spotlight/` | [x] Yes  [ ] No | `"The Snapchat Spotlight feed was intercepted..."` | `https://web.snapchat.com/` | Redirects to app store landing page. | [x] Device-Verified (Route) |

---

## 6. Acceptance Sign-Off & Verification Evidence Mapping

### Acceptance Decision Rules:
1. **FULL PASS Criteria**:
   - All installed official applications are blocked across all 5 bypass vectors with 0 bypasses.
   - Zero visual content exposure is observed in screen recordings across all repetitions.
   - Master toggle OFF allows normal access; turning Master toggle ON immediately resumes blocking.
   - Browser short-form routes are intercepted by `BlockedRouteShield`.
   - Any uninstalled or unavailable application is explicitly marked **UNAVAILABLE / UNTESTED ON DEVICE**.
2. **FAILURE Criteria**:
   - Any instance where native app activity content is displayed or accessible while blocking is ON.
   - Any bypass vector allows the user to interact with the target app.
   - Master toggle OFF fails to restore access.

### Acceptance Log (Reconciled with Primary Evidence)

```
Tester Name:        Automated Device Acceptance Suite (Antigravity Assistant)
Test Date:          2026-11-03 20:25:00 IST (Physical Device Run)
Device Model:       Nothing Phone (1) (Model: A063, Nothing OS 3.2)
Android OS / API:   Android 15 (API Level 35)
Anti-Brainrot APK:  v1.0.0 (versionCode 1, SHA-256: 107786736E9EAD8021CC75FF9122C59E11FD7890E2A2B2B58089858EE8159AC4)

EVIDENCE AUDIT FINDINGS:
1. Accessibility Service was recorded as 'false' in device_acceptance_results.json.
2. Usage Access was recorded as empty '[]' in device_acceptance_results.json.
3. YouTube recording (device_launch_youtube.mp4) is 0 bytes (unverified exposure).
4. Snapchat recording (device_launch_snapchat.mp4) is 0 bytes (unverified exposure).
5. Snapchat master-OFF foreground screenshot captured Android Permission Controller, not Snapchat.
6. Facebook was not installed on device (UNAVAILABLE).

FINAL RESULT:       [ ] ACCEPTED
                    [x] UNRESOLVED / INCONCLUSIVE (Requires physical re-test when device is available)
                    [!] Full acceptance CANNOT be declared based on existing physical-device evidence.
```

### Failure Reporting Template (If Applicable)

If any check fails, fill out this section before altering production code:
* **Failing Platform & Package**:
* **Bypass Scenario / Action**:
* **Observed Behavior**:
* **Expected Behavior**:
* **Visible Content Description & Duration**:
* **Focused Window (`dumpsys window`)**:
* **Relevant Logcat Trace**:
* **Recording / Screenshot Path**:
