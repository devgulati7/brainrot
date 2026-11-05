# Physical Device Test Handoff: Native App Blocking Verification

This guide outlines the exact setup procedure, prerequisites, and test execution matrix to verify continuous native-app blocking on a physical Android device (or Play Store-enabled emulator) with the official **Instagram**, **Facebook**, **Snapchat**, and **YouTube** apps installed.

> [!TIP]
> For the actionable, fillable physical-device testing acceptance checklist covering all 7 test categories, see:
> [`PHYSICAL_DEVICE_ACCEPTANCE_CHECKLIST.md`](file:///D:/Documents/GitHub/whatever/brainrot/verification_evidence/PHYSICAL_DEVICE_ACCEPTANCE_CHECKLIST.md)

---

## 1. APK Deliverables & Package Metadata

* **Primary Build Artifact**: [`app/build/outputs/apk/debug/app-debug.apk`](file:///D:/Documents/GitHub/whatever/brainrot/app/build/outputs/apk/debug/app-debug.apk)
* **Mirrored Verification Artifact**: [`verification_evidence/app-debug.apk`](file:///D:/Documents/GitHub/whatever/brainrot/verification_evidence/app-debug.apk)
* **Artifact Directory Copy**: [`app-debug.apk`](file:///C:/Users/Hp/.gemini/antigravity/brain/c1d3e792-edc0-459b-8018-c6c4b7daaeca/app-debug.apk)
* **Package Name**: `com.antibrainrot.app`
* **Version Name**: `1.0.0`
* **Version Code**: `1` (`versionCode = 1` in `app/build.gradle.kts`, confirmed via `aapt2 dump badging` and Android `dumpsys`)
* **Compile / Target Android Version**: Android 13 (API Level 33)
* **Manifest Min SDK**: API Level 26 (record physical device version; verified on Android 13 API 33 emulator)
* **SHA-256 Checksum**: `107786736E9EAD8021CC75FF9122C59E11FD7890E2A2B2B58089858EE8159AC4`
* **APK File Size**: `15,113,555` bytes (~15.1 MB)

---

## 2. Test Device Prerequisites & Installation

### A. Required Social Applications (Install from Official Google Play Store)
Ensure the official versions of all four target applications are installed on the device:
1. **YouTube**: `com.google.android.youtube`
2. **Instagram**: `com.instagram.android`
3. **Facebook**: `com.facebook.katana`
4. **Snapchat**: `com.snapchat.android`

### B. Installing Anti-Brainrot Debug APK
Connect the physical Android device via USB with USB Debugging enabled, then run:
```bash
adb install -r D:\Documents\GitHub\whatever\brainrot\verification_evidence\app-debug.apk
```

### C. System Permission & Service Setup Steps

Anti-Brainrot strictly requires only two system permissions: **Accessibility Service** and **Usage Access**. 

> [!NOTE]
> **Overlay Permission (`SYSTEM_ALERT_WINDOW`) Scope**:
> The application does **not** declare, request, or require `SYSTEM_ALERT_WINDOW` ("Display over other apps") in its manifest. The app blocking screen (`BlockingActivity`) is a standard full-screen `ComponentActivity` launched directly by `AntiBrainrotAccessibilityService` using `Intent.FLAG_ACTIVITY_NEW_TASK`. Native-app interception without overlay permission has been **verified on Android 13 (API 33) emulator** (with `SYSTEM_ALERT_WINDOW` explicitly set to `deny`). This conclusion is scoped strictly to the Android 13 (API 33) emulator environment and has not been tested or verified across other Android versions or OEM device manufacturers, which may have distinct background activity launch restrictions.

Execute the following ADB commands or configure them via device Settings:

1. **Accessibility Service** (Required for foreground window detection and immediate app interception):
   * *UI Path*: **Settings** $\rightarrow$ **Accessibility** $\rightarrow$ **Downloaded Apps** / **Installed Services** $\rightarrow$ **Anti-Brainrot** $\rightarrow$ Toggle **ON** $\rightarrow$ Tap **Allow**.
   * *ADB Command*:
     ```bash
     adb shell settings put secure enabled_accessibility_services com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService
     adb shell settings put secure accessibility_enabled 1
     ```

2. **Usage Access** (`PACKAGE_USAGE_STATS`) (Required for daily limit tracking and session metrics):
   * *UI Path*: **Settings** $\rightarrow$ **Apps** $\rightarrow$ **Special app access** $\rightarrow$ **Usage access** $\rightarrow$ **Anti-Brainrot** $\rightarrow$ Toggle **Permit usage access**.
   * *ADB Command*:
     ```bash
     adb shell appops set com.antibrainrot.app GET_USAGE_STATS allow
     ```

3. **Verify Service State in App**:
   Open Anti-Brainrot, tap **Settings** (top-right gear icon), and confirm:
   * **Accessibility Service**: Shows `"Active"` (green indicator).
   * **Usage Access**: Shows `"Granted"`.

---

## 3. Required Physical Device Acceptance Test Suite

> [!IMPORTANT]
> **Current Product Policy Alignment**:
> Native-app blocking is controlled exclusively by the master toggle **"Redirect Distraction Apps"**.
> **Focus Mode and daily usage limits do NOT decide or control native-app blocking.**
> For all required acceptance testing, keep **Focus Mode OFF**.

---

### Test Suite 1: Master App Blocking ON (`isAppBlockingEnabled = true`)
**Setup**:
1. Open Anti-Brainrot $\rightarrow$ **Settings** screen.
2. Turn master toggle **"Redirect Distraction Apps"** **ON**.
3. Confirm **Focus Mode** is **OFF**.

#### Required Case 1.1: Direct Launch Interception
Launch each installed official app using the standard launcher invocation (no activity guessing required):
* **YouTube**: `adb shell monkey -p com.google.android.youtube -c android.intent.category.LAUNCHER 1`
* **Instagram**: `adb shell monkey -p com.instagram.android -c android.intent.category.LAUNCHER 1`
* **Facebook**: `adb shell monkey -p com.facebook.katana -c android.intent.category.LAUNCHER 1`
* **Snapchat**: `adb shell monkey -p com.snapchat.android -c android.intent.category.LAUNCHER 1`

**Expected Outcome**: `BlockingActivity` appears full-screen with the matching title (`"YouTube Blocked"`, `"Instagram Blocked"`, `"Facebook Blocked"`, `"Snapchat Blocked"`). The target native app does not become usable.

#### Required Case 1.2: Bypass Resistance (5 Vectors $\times \ge 5$ Repetitions)
For each installed official app, test all 5 vectors:
1. **Direct Launch**: Launch from home.
2. **Back Relaunch**: Press Back from `BlockingActivity` $\rightarrow$ verify focus returns to launcher without exposing target app $\rightarrow$ relaunch target.
3. **Home Reopen**: Press Home $\rightarrow$ reopen target from launcher.
4. **Recents Return**: Open Recents overview $\rightarrow$ tap target card $\rightarrow$ verify immediate re-interception.
5. **Burst Rapid Launches**: Rapidly execute 5 successive launches:
   ```powershell
   1..5 | ForEach-Object { adb shell monkey -p <package_name> -c android.intent.category.LAUNCHER 1 }
   ```
**Expected Outcome**: `BlockingActivity` remains continuously focused throughout and after all attempts. Zero visual content exposure is observed.

---

### Test Suite 2: Master App Blocking OFF (`isAppBlockingEnabled = false`)
**Setup**:
1. Open Anti-Brainrot $\rightarrow$ **Settings** screen.
2. Turn master toggle **"Redirect Distraction Apps"** **OFF**.
3. Confirm **Focus Mode** is **OFF**.

#### Required Case 2.1: Normal Accessibility
Launch each installed official app:
* **YouTube**: `adb shell monkey -p com.google.android.youtube -c android.intent.category.LAUNCHER 1`
* **Instagram**: `adb shell monkey -p com.instagram.android -c android.intent.category.LAUNCHER 1`
* **Facebook**: `adb shell monkey -p com.facebook.katana -c android.intent.category.LAUNCHER 1`
* **Snapchat**: `adb shell monkey -p com.snapchat.android -c android.intent.category.LAUNCHER 1`

**Expected Outcome**: All four applications open normally and remain accessible in the foreground without interception.

#### Required Case 2.2: Re-Enablement Verification
Turn **"Redirect Distraction Apps"** back **ON** in Settings. Launch each app again.
**Expected Outcome**: `BlockingActivity` immediately intercepts all four applications.

---

### Test Suite 3: Clean Web Redirection & Route Shield Verification
1. With Master Blocking **ON**, launch Instagram native app.
2. When the `BlockingActivity` screen appears, tap **"Open Clean Web Version"**.
3. **Verify**:
   - Anti-Brainrot's internal browser opens and loads clean web home (`https://www.instagram.com/`).
   - Navigating to `https://www.instagram.com/reels/` displays the in-browser `BlockedRouteShield` Compose screen (`"Distraction Route Blocked"`).
4. Repeat for YouTube (`/shorts`), Facebook (`/reel/`), and Snapchat (`/spotlight/`).
5. **Live Feed Limitation Record**: If an unauthenticated mobile web page serves a static login gate (Instagram), login prompt (Facebook), or app redirect (Snapchat), record that as a known live-feed web limitation; do not claim live-feed dynamic DOM filtering is verified.

---

### Archived Reference: Legacy Diagnostic Matrix (Historical Reference Only - NOT Acceptance Criteria)

> [!NOTE]
> **Archived Matrix**: Under the current product policy, Focus Mode and daily limits do not decide native blocking. The matrix below represents historical regression diagnostics and must NOT be mistaken for the current required policy.

* Legacy Case A1: Master ON \| Focus Mode ON \| Daily Limit Below $\rightarrow$ BLOCKED
* Legacy Case A2: Master ON \| Focus Mode ON \| Daily Limit Above $\rightarrow$ BLOCKED
* Legacy Case A3: Master ON \| Focus Mode OFF \| Daily Limit Below $\rightarrow$ BLOCKED
* Legacy Case A4: Master ON \| Focus Mode OFF \| Daily Limit Above $\rightarrow$ BLOCKED
* Legacy Case B1: Master OFF \| Focus Mode ON \| Daily Limit Above $\rightarrow$ ACCESSIBLE
* Legacy Case B2: Master OFF \| Focus Mode OFF \| Daily Limit Below $\rightarrow$ ACCESSIBLE

---

## 4. Working Evidence Capture Commands (Windows PowerShell)

### A. Concurrent Screen Recording & Launch Execution

To capture launch video without blocking the PowerShell execution:

```powershell
# Set package to test (e.g. YouTube, Instagram, Facebook, Snapchat)
$pkg = "com.google.android.youtube"

# 1. Start concurrent screen recording in background
$rec = Start-Process adb -ArgumentList "shell screenrecord --time-limit 15 /sdcard/device_launch_$pkg.mp4" -NoNewWindow -PassThru
Start-Sleep -Milliseconds 800

# 2. Launch target app via launcher intent
adb shell monkey -p $pkg -c android.intent.category.LAUNCHER 1

# 3. Wait for BlockingActivity to settle
Start-Sleep -Seconds 3

# 4. Stop recording cleanly via SIGINT
adb shell pkill -2 screenrecord
$rec.WaitForExit()
Start-Sleep -Seconds 1

# 5. Pull recording to host machine
adb pull /sdcard/device_launch_$pkg.mp4 ./verification_evidence/recordings/
```

### B. Foreground Window Dump & Screenshot

```powershell
# Check top focused window
adb shell dumpsys window | Select-String "mCurrentFocus"

# Capture screen state
adb shell screencap -p /sdcard/screen_device_$pkg.png
adb pull /sdcard/screen_device_$pkg.png ./verification_evidence/screenshots/
adb shell rm /sdcard/screen_device_$pkg.png

# Capture relevant logcat trace
adb logcat -d -s AntiBrainrotA11y:V BlockingPolicy:V BlockingActivity:V SafeWebViewClient:V FilterEngine:V > ./verification_evidence/device_evidence/device_log_$pkg.log
```
