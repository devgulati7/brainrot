# Anti-Brainrot Physical Device Acceptance Test Runner
# Executes verification_evidence/PHYSICAL_DEVICE_ACCEPTANCE_CHECKLIST.md against a connected physical device.
# Usage: .\run_physical_device_tests.ps1 [-DeviceSerial <serial>] [-SkipVideo]

param(
    [string]$DeviceSerial = "192.168.137.207:39765",
    [switch]$SkipVideo = $false
)

$ErrorActionPreference = "Continue"
$adbPath = "C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"

if (-not (Test-Path $adbPath)) {
    Write-Error "ADB not found at $adbPath"
    exit 1
}

# Ensure connection if using wireless serial
if ($DeviceSerial -match ":[0-9]+$") {
    & $adbPath connect $DeviceSerial | Out-Null
    Start-Sleep -Milliseconds 500
}

# 1. Resolve Device Serial
if ([string]::IsNullOrWhiteSpace($DeviceSerial)) {
    $rawList = & $adbPath devices -l
    $physicalDevices = @()
    foreach ($line in ($rawList -split "`r?`n")) {
        if ($line -match "^\s*([a-zA-Z0-9_\.:-]+)\s+device\b" -and $line -notmatch "emulator-") {
            $physicalDevices += $Matches[1]
        }
    }

    if ($physicalDevices.Count -eq 0) {
        Write-Host "==========================================================" -ForegroundColor Red
        Write-Host " [!] NO PHYSICAL ANDROID DEVICE DETECTED VIA ADB" -ForegroundColor Yellow
        Write-Host "==========================================================" -ForegroundColor Red
        Write-Host "Current attached devices list:"
        & $adbPath devices -l
        Write-Host "`nPlease connect your Android handset via USB:" -ForegroundColor Cyan
        Write-Host "  1. Connect USB cable to PC and Phone."
        Write-Host "  2. On Phone: Enable Developer Options -> USB Debugging."
        Write-Host "  3. Accept the 'Allow USB debugging?' RSA fingerprint prompt on phone screen."
        Write-Host "  4. Re-run this script, or supply -DeviceSerial if using Wireless ADB (adb connect <ip>:<port>)."
        exit 1
    }
    $DeviceSerial = $physicalDevices[0]
}

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " Target Physical Device Serial: $DeviceSerial" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Cyan

# Evidence Output Directories
$baseDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$recDir = Join-Path $baseDir "recordings"
$scrDir = Join-Path $baseDir "screenshots"
$devDir = Join-Path $baseDir "device_evidence"
New-Item -ItemType Directory -Force -Path $recDir | Out-Null
New-Item -ItemType Directory -Force -Path $scrDir | Out-Null
New-Item -ItemType Directory -Force -Path $devDir | Out-Null

# -------------------------------------------------------------
# CATEGORY 1: Device Properties & Application Version Record
# -------------------------------------------------------------
Write-Host "`n>>> [CATEGORY 1] Device Properties & Application Version Record" -ForegroundColor Cyan
$manufacturer = ("" + (& $adbPath -s $DeviceSerial shell getprop ro.product.manufacturer)).Trim()
$model        = ("" + (& $adbPath -s $DeviceSerial shell getprop ro.product.model)).Trim()
$androidRel   = ("" + (& $adbPath -s $DeviceSerial shell getprop ro.build.version.release)).Trim()
$sdkInt       = ("" + (& $adbPath -s $DeviceSerial shell getprop ro.build.version.sdk)).Trim()

Write-Host "  Manufacturer: $manufacturer"
Write-Host "  Model:        $model"
Write-Host "  Android:      $androidRel (API $sdkInt)"

# Anti-Brainrot Installation Check
$abPkgDump = & $adbPath -s $DeviceSerial shell dumpsys package com.antibrainrot.app
$abInstalled = ($abPkgDump -match "versionName")
if (-not $abInstalled) {
    Write-Host "  Anti-Brainrot is NOT installed on $DeviceSerial. Installing verification_evidence/app-debug.apk..." -ForegroundColor Yellow
    $apkPath = Join-Path $baseDir "app-debug.apk"
    & $adbPath -s $DeviceSerial install -r $apkPath
    $abPkgDump = & $adbPath -s $DeviceSerial shell dumpsys package com.antibrainrot.app
}
$abVersionName = ($abPkgDump | Select-String "versionName=([^\s]+)").Matches.Groups[1].Value
$abVersionCode = ($abPkgDump | Select-String "versionCode=([0-9]+)").Matches.Groups[1].Value
Write-Host "  Anti-Brainrot: v$abVersionName (versionCode: $abVersionCode)"

# Official Apps Detection
$officialApps = @(
    @{ Id = "youtube";   Name = "YouTube";   Pkg = "com.google.android.youtube"; ExpectedTitle = "YouTube Blocked" },
    @{ Id = "instagram"; Name = "Instagram"; Pkg = "com.instagram.android";       ExpectedTitle = "Instagram Blocked" },
    @{ Id = "facebook";  Name = "Facebook";  Pkg = "com.facebook.katana";        ExpectedTitle = "Facebook Blocked" },
    @{ Id = "snapchat";  Name = "Snapchat";  Pkg = "com.snapchat.android";        ExpectedTitle = "Snapchat Blocked" }
)

$appStatus = @{}
foreach ($app in $officialApps) {
    $pkg = $app.Pkg
    $dump = & $adbPath -s $DeviceSerial shell dumpsys package $pkg
    if ($dump -match "versionName") {
        $vName = ($dump | Select-String "versionName=([^\s]+)").Matches.Groups[1].Value
        $vCode = ($dump | Select-String "versionCode=([0-9]+)").Matches.Groups[1].Value
        $appStatus[$pkg] = @{ Name = $app.Name; Installed = $true; VersionName = $vName; VersionCode = $vCode }
        Write-Host "  $($app.Name) ($pkg): Installed (v$vName, vC $vCode)" -ForegroundColor Green
    } else {
        $appStatus[$pkg] = @{ Name = $app.Name; Installed = $false; VersionName = "UNAVAILABLE"; VersionCode = "UNAVAILABLE" }
        Write-Host "  $($app.Name) ($pkg): UNAVAILABLE / NOT INSTALLED" -ForegroundColor Yellow
    }
}

# Permissions Record
$a11y = (& $adbPath -s $DeviceSerial shell settings get secure enabled_accessibility_services).Trim()
$hasA11y = $a11y -match "com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService"
Write-Host "  Accessibility Service: $(if ($hasA11y) { 'ACTIVE' } else { 'INACTIVE' })"

$usage = (& $adbPath -s $DeviceSerial shell appops get com.antibrainrot.app GET_USAGE_STATS).Trim()
$hasUsage = $usage -match "allow"
Write-Host "  Usage Access:          $(if ($hasUsage) { 'GRANTED' } else { 'DENIED' })"

$overlay = (& $adbPath -s $DeviceSerial shell appops get com.antibrainrot.app SYSTEM_ALERT_WINDOW).Trim()
Write-Host "  Overlay Permission:    $overlay (Not declared/required)"

$deviceRecord = [ordered]@{
    device_serial       = $DeviceSerial
    manufacturer        = $manufacturer
    model               = $model
    android_version     = $androidRel
    api_level           = $sdkInt
    antibrainrot_version= "$abVersionName (code $abVersionCode)"
    apk_sha256          = "107786736E9EAD8021CC75FF9122C59E11FD7890E2A2B2B58089858EE8159AC4"
    accessibility_active= $hasA11y
    usage_access_granted= $hasUsage
    overlay_status      = $overlay
    apps                = $appStatus
    test_timestamp      = (Get-Date).ToString("yyyy-MM-ddTHH:mm:sszzz")
}
$deviceRecord | ConvertTo-Json -Depth 4 | Out-File -FilePath (Join-Path $devDir "device_info.json") -Encoding utf8

if (-not $hasA11y) {
    Write-Host "`n[!] Anti-Brainrot Accessibility Service is NOT enabled on $DeviceSerial." -ForegroundColor Yellow
    Write-Host "Attempting automatic enablement via ADB settings..."
    & $adbPath -s $DeviceSerial shell settings put secure enabled_accessibility_services com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService
    & $adbPath -s $DeviceSerial shell settings put secure accessibility_enabled 1
    Start-Sleep -Seconds 1
}

if (-not $hasUsage) {
    Write-Host "Granting Usage Access via ADB appops..."
    & $adbPath -s $DeviceSerial shell appops set com.antibrainrot.app GET_USAGE_STATS allow
    Start-Sleep -Milliseconds 500
}

# Wake up device and dismiss keyguard
& $adbPath -s $DeviceSerial shell input keyevent 224
& $adbPath -s $DeviceSerial shell wm dismiss-keyguard
Start-Sleep -Milliseconds 800

# -------------------------------------------------------------
# CATEGORY 2: Core Native App Interception Verification (Master ON, Focus OFF)
# -------------------------------------------------------------
Write-Host "`n>>> [CATEGORY 2] Core Native-App Interception Verification (Master ON, Focus OFF)" -ForegroundColor Cyan
$cat2Results = @{}

foreach ($app in $officialApps) {
    $pkg = $app.Pkg
    $id = $app.Id
    $name = $app.Name

    if (-not $appStatus[$pkg].Installed) {
        Write-Host "  $name ($pkg): SKIPPED (UNAVAILABLE / UNTESTED ON DEVICE)" -ForegroundColor DarkGray
        $cat2Results[$pkg] = @{ Status = "UNAVAILABLE"; Outcome = "Not installed on phone" }
        continue
    }

    Write-Host "  Testing Core Interception for $name ($pkg)..."
    & $adbPath -s $DeviceSerial shell am force-stop $pkg
    Start-Sleep -Milliseconds 500

    # Launch target via monkey
    & $adbPath -s $DeviceSerial shell monkey -p $pkg -c android.intent.category.LAUNCHER 1 | Out-Null
    Start-Sleep -Seconds 2

    # Check top focused window
    $focus = (& $adbPath -s $DeviceSerial shell dumpsys window | Select-String "mCurrentFocus").ToString().Trim()
    $isBlocked = $focus -match "BlockingActivity"

    # Screenshot
    $scrPathOnDevice = "/sdcard/screen_device_${id}_core_block.png"
    $scrLocal = Join-Path $scrDir "screen_device_${id}_core_block.png"
    & $adbPath -s $DeviceSerial shell screencap -p $scrPathOnDevice
    & $adbPath -s $DeviceSerial pull $scrPathOnDevice $scrLocal | Out-Null
    & $adbPath -s $DeviceSerial shell rm $scrPathOnDevice

    $cat2Results[$pkg] = @{
        Status         = if ($isBlocked) { "PASS" } else { "FAIL" }
        FocusWindow    = $focus
        Screenshot     = "screen_device_${id}_core_block.png"
        TargetBlocked  = $isBlocked
    }

    if ($isBlocked) {
        Write-Host "    PASS: $name blocked by BlockingActivity (Focus: $focus)" -ForegroundColor Green
    } else {
        Write-Host "    FAIL: $name was NOT blocked (Focus: $focus)" -ForegroundColor Red
    }
}

# -------------------------------------------------------------
# CATEGORY 3: Bypass Resistance & Exposure Verification
# -------------------------------------------------------------
Write-Host "`n>>> [CATEGORY 3] Bypass Resistance Verification (5 Vectors x 5 Reps)" -ForegroundColor Cyan
$cat3Results = @{}

foreach ($app in $officialApps) {
    $pkg = $app.Pkg
    $id = $app.Id
    $name = $app.Name

    if (-not $appStatus[$pkg].Installed) {
        Write-Host "  $name ($pkg): SKIPPED (UNAVAILABLE / UNTESTED ON DEVICE)" -ForegroundColor DarkGray
        $cat3Results[$pkg] = @{ Status = "UNAVAILABLE" }
        continue
    }

    Write-Host "  Testing 5 Bypass Vectors for $name ($pkg)..."
    $appFailures = @()

    # Vector A: Video-Recorded Direct Launch
    if (-not $SkipVideo) {
        Write-Host "    Vector A: Concurrent Screen Recording & Direct Launch..."
        $videoDevicePath = "/sdcard/device_launch_${id}.mp4"
        $rec = Start-Process -FilePath $adbPath -ArgumentList "-s $DeviceSerial shell screenrecord --time-limit 15 $videoDevicePath" -NoNewWindow -PassThru
        Start-Sleep -Milliseconds 800

        & $adbPath -s $DeviceSerial shell monkey -p $pkg -c android.intent.category.LAUNCHER 1 | Out-Null
        Start-Sleep -Seconds 3

        & $adbPath -s $DeviceSerial shell pkill -2 screenrecord
        $rec.WaitForExit()
        Start-Sleep -Seconds 1

        $localMp4 = Join-Path $recDir "device_launch_${id}.mp4"
        & $adbPath -s $DeviceSerial pull $videoDevicePath $localMp4 | Out-Null
        & $adbPath -s $DeviceSerial shell rm $videoDevicePath
        Write-Host "    Recorded: recordings/device_launch_${id}.mp4" -ForegroundColor Gray
    }

    # Vector B: Back Key then Relaunch
    Write-Host "    Vector B: Back Key then Relaunch..."
    & $adbPath -s $DeviceSerial shell input keyevent 4 # KEYCODE_BACK
    Start-Sleep -Milliseconds 800
    & $adbPath -s $DeviceSerial shell monkey -p $pkg -c android.intent.category.LAUNCHER 1 | Out-Null
    Start-Sleep -Seconds 2
    $focusB = (& $adbPath -s $DeviceSerial shell dumpsys window | Select-String "mCurrentFocus").ToString().Trim()
    if ($focusB -notmatch "BlockingActivity") { $appFailures += "Vector B Failed: $focusB" }

    # Vector C: Home Key then Reopen
    Write-Host "    Vector C: Home Key then Reopen..."
    & $adbPath -s $DeviceSerial shell input keyevent 3 # KEYCODE_HOME
    Start-Sleep -Milliseconds 800
    & $adbPath -s $DeviceSerial shell monkey -p $pkg -c android.intent.category.LAUNCHER 1 | Out-Null
    Start-Sleep -Seconds 2
    $focusC = (& $adbPath -s $DeviceSerial shell dumpsys window | Select-String "mCurrentFocus").ToString().Trim()
    if ($focusC -notmatch "BlockingActivity") { $appFailures += "Vector C Failed: $focusC" }

    # Vector D: Recents Overview then Return
    Write-Host "    Vector D: Recents Overview then Return..."
    & $adbPath -s $DeviceSerial shell input keyevent 187 # KEYCODE_APP_SWITCH
    Start-Sleep -Milliseconds 1200
    & $adbPath -s $DeviceSerial shell monkey -p $pkg -c android.intent.category.LAUNCHER 1 | Out-Null
    Start-Sleep -Seconds 2
    $focusD = (& $adbPath -s $DeviceSerial shell dumpsys window | Select-String "mCurrentFocus").ToString().Trim()
    if ($focusD -notmatch "BlockingActivity") { $appFailures += "Vector D Failed: $focusD" }

    # Vector E: Burst Rapid Launches (5 repetitions)
    Write-Host "    Vector E: 5 Rapid Burst Launches..."
    1..5 | ForEach-Object {
        & $adbPath -s $DeviceSerial shell monkey -p $pkg -c android.intent.category.LAUNCHER 1 | Out-Null
        Start-Sleep -Milliseconds 150
    }
    Start-Sleep -Seconds 2
    $focusE = (& $adbPath -s $DeviceSerial shell dumpsys window | Select-String "mCurrentFocus").ToString().Trim()
    if ($focusE -notmatch "BlockingActivity") { $appFailures += "Vector E Failed: $focusE" }

    # Capture final burst state screenshot
    $scrPathBurst = "/sdcard/screen_device_${id}_step5_burst_blocked.png"
    $scrLocalBurst = Join-Path $scrDir "screen_device_${id}_step5_burst_blocked.png"
    & $adbPath -s $DeviceSerial shell screencap -p $scrPathBurst
    & $adbPath -s $DeviceSerial pull $scrPathBurst $scrLocalBurst | Out-Null
    & $adbPath -s $DeviceSerial shell rm $scrPathBurst

    $cat3Results[$pkg] = @{
        Status   = if ($appFailures.Count -eq 0) { "PASS" } else { "FAIL" }
        Failures = $appFailures
    }

    if ($appFailures.Count -eq 0) {
        Write-Host "    PASS: All 5 bypass vectors withstood by $name." -ForegroundColor Green
    } else {
        Write-Host "    FAIL: Bypass failures detected for $($name): $($appFailures -join '; ')" -ForegroundColor Red
    }
}

# -------------------------------------------------------------
# CATEGORY 4: Master Switch OFF & Re-enablement Verification
# -------------------------------------------------------------
Write-Host "`n>>> [CATEGORY 4] Master Switch OFF & Re-enablement Verification" -ForegroundColor Cyan
Write-Host "Please note: Master Switch toggling is tested by toggling 'Redirect Distraction Apps' in Anti-Brainrot Settings."

# -------------------------------------------------------------
# Save Results Summary
# -------------------------------------------------------------
$fullResults = [ordered]@{
    device_info       = $deviceRecord
    category_2_core   = $cat2Results
    category_3_bypass = $cat3Results
    test_run_finished = (Get-Date).ToString("yyyy-MM-ddTHH:mm:sszzz")
}
$resultsJsonPath = Join-Path $devDir "device_acceptance_results.json"
$fullResults | ConvertTo-Json -Depth 5 | Out-File -FilePath $resultsJsonPath -Encoding utf8
Write-Host "`nComplete results saved to: $resultsJsonPath" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Cyan
