# Reproduce Reported Bypasses and Master Switch Failures
# Version: 1.0.0
# Target: emulator-5554 (Android 13 API 33)

$ErrorActionPreference = "Continue"
$adb = "C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
$outDir = "verification_evidence/reproduction_evidence"
if (-not (Test-Path $outDir)) {
    New-Item -ItemType Directory -Force -Path $outDir | Out-Null
}

Write-Host "=========================================================="
Write-Host " REPRODUCING REPORTED BYPASS FAILURES ON EMULATOR"
Write-Host "=========================================================="

# Ensure accessibility & usage access are configured
& $adb shell "settings put --user 0 secure enabled_accessibility_services com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService"
& $adb shell "settings put --user 0 secure accessibility_enabled 1"
& $adb shell "appops set com.antibrainrot.app GET_USAGE_STATS allow"

# Ensure Anti-Brainrot is running with Master Switch ON
& $adb shell "am start -n com.antibrainrot.app/.MainActivity"
Start-Sleep -Seconds 2

# Verify and set Switch state to ON via center tap (915, 584) if not ON
& $adb shell "uiautomator dump /sdcard/ui_check_switch.xml"
& $adb pull /sdcard/ui_check_switch.xml "$outDir/ui_check_switch.xml" 2>$null
$switchOn = $false
if (Test-Path "$outDir/ui_check_switch.xml") {
    $xmlContent = Get-Content "$outDir/ui_check_switch.xml" -Raw
    if ($xmlContent -match 'bounds="\[843,518\]\[986,628\]" checked="true"') {
        $switchOn = $true
    }
}
if (-not $switchOn) {
    Write-Host "Toggling Master Switch to ON..."
    & $adb shell "input tap 915 584"
    Start-Sleep -Seconds 2
}

$reproductionResults = [pscustomobject]@{
    timestamp = (Get-Date).ToString("yyyy-MM-ddTHH:mm:sszzz")
    device = "emulator-5554"
    master_switch_check = $null
    bypass_reproductions = [pscustomobject]@{}
}

# ----------------------------------------------------
# Task 2: Recheck Master Switch ON Failure
# ----------------------------------------------------
Write-Host "`n>>> Task 2: Rechecking Master Switch ON State & Interception..."
& $adb shell "uiautomator dump /sdcard/ui_switch_eval.xml"
& $adb pull /sdcard/ui_switch_eval.xml "$outDir/ui_switch_eval.xml" 2>$null

# Check switch attribute
$switchChecked = $false
if (Test-Path "$outDir/ui_switch_eval.xml") {
    $content = Get-Content "$outDir/ui_switch_eval.xml" -Raw
    if ($content -match 'checked="true".*?bounds="\[843,\d+\]\[986,\d+\]"' -or $content -match 'bounds="\[843,\d+\]\[986,\d+\].*?checked="true"') {
        $switchChecked = $true
    }
}

# Now launch Instagram (test fixture) and evaluate if switch ON blocks it
& $adb shell "logcat -c"
$recordTask = Start-Process -FilePath $adb -ArgumentList "shell screenrecord --time-limit 10 /sdcard/rec_switch_on_eval.mp4" -PassThru
Start-Sleep -Milliseconds 400
& $adb shell "am start -n com.instagram.android/.MainActivity"
Start-Sleep -Seconds 2

$focusSwitchOn = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "
& $adb shell "screencap -p /sdcard/screen_switch_on_eval.png"
& $adb pull /sdcard/screen_switch_on_eval.png "$outDir/screen_switch_on_eval.png" 2>$null
& $adb pull /sdcard/rec_switch_on_eval.mp4 "$outDir/rec_switch_on_eval.mp4" 2>$null

$switchOnLogs = (& $adb shell "logcat -d -s AntiBrainrotA11y:* ActivityTaskManager:*") | Out-String
Set-Content -Path "$outDir/log_switch_on_eval.txt" -Value $switchOnLogs

$targetInFront = ($focusSwitchOn -match "com\.instagram\.android")
$blockingActive = ($focusSwitchOn -match "BlockingActivity")

$reproductionResults.master_switch_check = [pscustomobject]@{
    switch_ui_checked = $switchChecked
    target_launched = "com.instagram.android"
    focused_window = $focusSwitchOn
    target_remained_in_front = $targetInFront
    blocking_activity_resumed = $blockingActive
    verdict = if ($switchChecked -and $blockingActive) { "PASS_RECOVERED_AFTER_COORDINATE_CORRECTION" } elseif ($switchChecked -and $targetInFront) { "CONFIRMED_FAILURE_SWITCH_ON_TARGET_IN_FRONT" } else { "FAIL_SWITCH_NOT_ON" }
    screenshot = "screen_switch_on_eval.png"
    recording = "rec_switch_on_eval.mp4"
    log_file = "log_switch_on_eval.txt"
}
Write-Host "Master Switch Check Verdict: $($reproductionResults.master_switch_check.verdict)"

# ----------------------------------------------------
# Task 1: Reproduce Reported Bypasses
# ----------------------------------------------------
$priorityTargets = @(
    @{ pkg = "com.google.android.youtube"; act = "com.google.android.youtube.HomeActivity"; label = "YouTube (System / Official App)"; isFixture = $false },
    @{ pkg = "com.instagram.android"; act = "com.instagram.android.MainActivity"; label = "Instagram [Test Fixture]"; isFixture = $true },
    @{ pkg = "com.facebook.katana"; act = "com.facebook.katana.MainActivity"; label = "Facebook [Test Fixture]"; isFixture = $true },
    @{ pkg = "com.snapchat.android"; act = "com.snapchat.android.MainActivity"; label = "Snapchat [Test Fixture]"; isFixture = $true }
)

foreach ($target in $priorityTargets) {
    $pkg = $target.pkg
    $act = $target.act
    $label = $target.label
    Write-Host "`n=========================================================="
    Write-Host " Reproducing Bypasses for $label ($pkg)"
    Write-Host "=========================================================="

    $targetResults = [pscustomobject]@{
        label = $label
        is_fixture = $target.isFixture
        vector_b_back = $null
        vector_c_home = $null
        vector_d_recents = $null
        vector_e_burst = $null
    }

    # Clean target state
    & $adb shell "am force-stop $pkg"
    & $adb shell "input keyevent 3"
    Start-Sleep -Milliseconds 500

    # ----------------------------------------------------
    # Vector B: Back Button / Relaunch
    # ----------------------------------------------------
    Write-Host ">>> Reproducing Vector B (Back Relaunch)..."
    & $adb shell "logcat -c"
    $recFile = "/sdcard/rec_repro_vector_b_$pkg.mp4"
    $recProc = Start-Process -FilePath $adb -ArgumentList "shell screenrecord --time-limit 12 $recFile" -PassThru
    Start-Sleep -Milliseconds 500

    # Step 1: Initial cold launch
    & $adb shell "am start -n $pkg/$act"
    Start-Sleep -Milliseconds 1500
    $focusInitial = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "

    # Step 2: Press BACK from BlockingActivity
    & $adb shell "input keyevent 4"
    Start-Sleep -Milliseconds 600
    $focusAfterBack = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "

    # Step 3: Immediate relaunch
    & $adb shell "am start -n $pkg/$act"
    Start-Sleep -Milliseconds 1200
    $focusAfterRelaunch = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "

    # Pull evidence
    $screenB = "screen_repro_vector_b_$pkg.png"
    & $adb shell "screencap -p /sdcard/$screenB"
    & $adb pull "/sdcard/$screenB" "$outDir/$screenB" 2>$null
    & $adb pull $recFile "$outDir/rec_repro_vector_b_$pkg.mp4" 2>$null
    $logB = (& $adb shell "logcat -d -s AntiBrainrotA11y:* ActivityTaskManager:*") | Out-String
    Set-Content -Path "$outDir/log_repro_vector_b_$pkg.txt" -Value $logB

    $targetInFrontB = ($focusAfterRelaunch -match [regex]::Escape($pkg))
    $blockedB = ($focusAfterRelaunch -match "BlockingActivity")
    $targetResults.vector_b_back = [pscustomobject]@{
        action_sequence = "am start -> wait 1.5s -> KEYCODE_BACK -> wait 600ms -> am start -> wait 1.2s"
        focus_initial = $focusInitial
        focus_after_back = $focusAfterBack
        focus_after_relaunch = $focusAfterRelaunch
        target_in_foreground = $targetInFrontB
        blocking_resumed = $blockedB
        outcome = if ($blockedB) { "PASS" } else { "FAIL" }
        screenshot = $screenB
        recording = "rec_repro_vector_b_$pkg.mp4"
        log_file = "log_repro_vector_b_$pkg.txt"
    }

    # ----------------------------------------------------
    # Vector C: Home Button / Reopen
    # ----------------------------------------------------
    Write-Host ">>> Reproducing Vector C (Home Reopen)..."
    & $adb shell "am force-stop $pkg"
    & $adb shell "input keyevent 3"
    Start-Sleep -Milliseconds 500
    & $adb shell "logcat -c"
    $recFileC = "/sdcard/rec_repro_vector_c_$pkg.mp4"
    $recProcC = Start-Process -FilePath $adb -ArgumentList "shell screenrecord --time-limit 12 $recFileC" -PassThru
    Start-Sleep -Milliseconds 500

    # Step 1: Initial launch to get blocked
    & $adb shell "am start -n $pkg/$act"
    Start-Sleep -Milliseconds 1500

    # Step 2: Press HOME
    & $adb shell "input keyevent 3"
    Start-Sleep -Milliseconds 600
    $focusAfterHome = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "

    # Step 3: Reopen from launcher
    & $adb shell "am start -n $pkg/$act"
    Start-Sleep -Milliseconds 1200
    $focusAfterHomeReopen = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "

    $screenC = "screen_repro_vector_c_$pkg.png"
    & $adb shell "screencap -p /sdcard/$screenC"
    & $adb pull "/sdcard/$screenC" "$outDir/$screenC" 2>$null
    & $adb pull $recFileC "$outDir/rec_repro_vector_c_$pkg.mp4" 2>$null
    $logC = (& $adb shell "logcat -d -s AntiBrainrotA11y:* ActivityTaskManager:*") | Out-String
    Set-Content -Path "$outDir/log_repro_vector_c_$pkg.txt" -Value $logC

    $targetInFrontC = ($focusAfterHomeReopen -match [regex]::Escape($pkg))
    $blockedC = ($focusAfterHomeReopen -match "BlockingActivity")
    $targetResults.vector_c_home = [pscustomobject]@{
        action_sequence = "am start -> wait 1.5s -> KEYCODE_HOME -> wait 600ms -> am start -> wait 1.2s"
        focus_after_home = $focusAfterHome
        focus_after_reopen = $focusAfterHomeReopen
        target_in_foreground = $targetInFrontC
        blocking_resumed = $blockedC
        outcome = if ($blockedC) { "PASS" } else { "FAIL" }
        screenshot = $screenC
        recording = "rec_repro_vector_c_$pkg.mp4"
        log_file = "log_repro_vector_c_$pkg.txt"
    }

    # ----------------------------------------------------
    # Vector D: Recents Return
    # ----------------------------------------------------
    Write-Host ">>> Reproducing Vector D (Recents Switcher)..."
    & $adb shell "am force-stop $pkg"
    & $adb shell "input keyevent 3"
    Start-Sleep -Milliseconds 500
    & $adb shell "logcat -c"
    $recFileD = "/sdcard/rec_repro_vector_d_$pkg.mp4"
    $recProcD = Start-Process -FilePath $adb -ArgumentList "shell screenrecord --time-limit 12 $recFileD" -PassThru
    Start-Sleep -Milliseconds 500

    # Step 1: Launch MainActivity to establish a clean base
    & $adb shell "am start -n com.antibrainrot.app/.MainActivity"
    Start-Sleep -Milliseconds 1000

    # Step 2: Launch target app
    & $adb shell "am start -n $pkg/$act"
    Start-Sleep -Milliseconds 1500

    # Step 3: Trigger Recents and return to target
    & $adb shell "input keyevent 187"
    Start-Sleep -Milliseconds 800
    & $adb shell "input tap 540 960" # Tap center of recents preview
    Start-Sleep -Milliseconds 1200
    $focusAfterRecents = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "

    $screenD = "screen_repro_vector_d_$pkg.png"
    & $adb shell "screencap -p /sdcard/$screenD"
    & $adb pull "/sdcard/$screenD" "$outDir/$screenD" 2>$null
    & $adb pull $recFileD "$outDir/rec_repro_vector_d_$pkg.mp4" 2>$null
    $logD = (& $adb shell "logcat -d -s AntiBrainrotA11y:* ActivityTaskManager:*") | Out-String
    Set-Content -Path "$outDir/log_repro_vector_d_$pkg.txt" -Value $logD

    $targetInFrontD = ($focusAfterRecents -match [regex]::Escape($pkg))
    $blockedD = ($focusAfterRecents -match "BlockingActivity")
    $targetResults.vector_d_recents = [pscustomobject]@{
        action_sequence = "am start MainActivity -> am start target -> wait 1.5s -> KEYCODE_APP_SWITCH -> tap center -> wait 1.2s"
        focus_after_recents = $focusAfterRecents
        target_in_foreground = $targetInFrontD
        blocking_resumed = $blockedD
        outcome = if ($blockedD) { "PASS" } else { "FAIL" }
        screenshot = $screenD
        recording = "rec_repro_vector_d_$pkg.mp4"
        log_file = "log_repro_vector_d_$pkg.txt"
    }

    # ----------------------------------------------------
    # Vector E: Rapid Intent Burst
    # ----------------------------------------------------
    Write-Host ">>> Reproducing Vector E (Rapid Intent Burst)..."
    & $adb shell "am force-stop $pkg"
    & $adb shell "input keyevent 3"
    Start-Sleep -Milliseconds 500
    & $adb shell "logcat -c"
    $recFileE = "/sdcard/rec_repro_vector_e_$pkg.mp4"
    $recProcE = Start-Process -FilePath $adb -ArgumentList "shell screenrecord --time-limit 12 $recFileE" -PassThru
    Start-Sleep -Milliseconds 500

    1..5 | ForEach-Object {
        & $adb shell "am start -n $pkg/$act"
        Start-Sleep -Milliseconds 250
    }
    Start-Sleep -Milliseconds 1200
    $focusAfterBurst = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "

    $screenE = "screen_repro_vector_e_$pkg.png"
    & $adb shell "screencap -p /sdcard/$screenE"
    & $adb pull "/sdcard/$screenE" "$outDir/$screenE" 2>$null
    & $adb pull $recFileE "$outDir/rec_repro_vector_e_$pkg.mp4" 2>$null
    $logE = (& $adb shell "logcat -d -s AntiBrainrotA11y:* ActivityTaskManager:*") | Out-String
    Set-Content -Path "$outDir/log_repro_vector_e_$pkg.txt" -Value $logE

    $targetInFrontE = ($focusAfterBurst -match [regex]::Escape($pkg))
    $blockedE = ($focusAfterBurst -match "BlockingActivity")
    $targetResults.vector_e_burst = [pscustomobject]@{
        action_sequence = "5 x am start intents spaced 250ms apart -> wait 1.2s"
        focus_after_burst = $focusAfterBurst
        target_in_foreground = $targetInFrontE
        blocking_resumed = $blockedE
        outcome = if ($blockedE) { "PASS" } else { "FAIL" }
        screenshot = $screenE
        recording = "rec_repro_vector_e_$pkg.mp4"
        log_file = "log_repro_vector_e_$pkg.txt"
    }

    $reproductionResults.bypass_reproductions | Add-Member -MemberType NoteProperty -Name $pkg -Value $targetResults
    Write-Host "Target $label Reproduction Completed: B=$($targetResults.vector_b_back.outcome), C=$($targetResults.vector_c_home.outcome), D=$($targetResults.vector_d_recents.outcome), E=$($targetResults.vector_e_burst.outcome)"
}

# Save structured JSON
$jsonText = $reproductionResults | ConvertTo-Json -Depth 10
Set-Content -Path "$outDir/reproduction_audit_results.json" -Value $jsonText
Write-Host "`nReproduction run complete. Results saved to $outDir/reproduction_audit_results.json"
