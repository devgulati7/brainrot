# Clean Reproduction Script for Priority Platforms
# Target: emulator-5554 (Android 13 API 33)

$ErrorActionPreference = "Continue"
$adb = "C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
$outDir = "verification_evidence/reproduction_evidence"
if (-not (Test-Path $outDir)) {
    New-Item -ItemType Directory -Force -Path $outDir | Out-Null
}

Write-Host "=========================================================="
Write-Host " RIGOROUS BYPASS REPRODUCTION ON EMULATOR-5554"
Write-Host "=========================================================="

# 1. Ensure Accessibility Service and Usage Access are enabled
& $adb shell "settings put --user 0 secure enabled_accessibility_services com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService"
& $adb shell "settings put --user 0 secure accessibility_enabled 1"
& $adb shell "appops set com.antibrainrot.app GET_USAGE_STATS allow"
& $adb shell "am start -n com.antibrainrot.app/.MainActivity"
Start-Sleep -Seconds 2

for ($i = 0; $i -lt 10; $i++) {
    $a11y = (& $adb shell "dumpsys accessibility") -join " "
    if ($a11y -match "Bound services:.*Anti-Brainrot") {
        Write-Host "Accessibility Service confirmed bound."
        break
    }
    Start-Sleep -Seconds 1
}

# Check switch state via UI hierarchy
& $adb shell "uiautomator dump /sdcard/ui_rep_switch.xml"
& $adb pull /sdcard/ui_rep_switch.xml "$outDir/ui_rep_switch.xml" 2>$null
$switchXml = if (Test-Path "$outDir/ui_rep_switch.xml") { Get-Content "$outDir/ui_rep_switch.xml" -Raw } else { "" }
if ($switchXml -notmatch 'bounds="\[843,\d+\]\[986,\d+\].*?checked="true"' -and $switchXml -notmatch 'checked="true".*?bounds="\[843,\d+\]\[986,\d+\]"') {
    Write-Host "Toggling Master Switch to ON at center coordinates (915, 584)..."
    & $adb shell "input tap 915 584"
    Start-Sleep -Seconds 2
}

# Helper to cleanly record a video for $durationSeconds
function Record-CleanVideo([string]$devicePath, [int]$durationSeconds, [scriptblock]$action) {
    # Start screenrecord
    $proc = Start-Process -FilePath $adb -ArgumentList "shell screenrecord --time-limit $durationSeconds $devicePath" -PassThru
    Start-Sleep -Milliseconds 600
    
    # Execute action
    & $action
    
    # Wait for screenrecord to complete cleanly so moov atom is written
    $proc.WaitForExit()
    Start-Sleep -Milliseconds 500
}

$reproductionData = [pscustomobject]@{
    timestamp = (Get-Date).ToString("yyyy-MM-ddTHH:mm:sszzz")
    device = "emulator-5554"
    platform_cases = [pscustomobject]@{}
}

$platforms = @(
    @{ Id = "youtube"; Pkg = "com.google.android.youtube"; LaunchCmd = "monkey -p com.google.android.youtube -c android.intent.category.LAUNCHER 1"; Label = "YouTube (System / Official App)"; IsFixture = $false },
    @{ Id = "instagram"; Pkg = "com.instagram.android"; LaunchCmd = "am start -n com.instagram.android/.MainActivity"; Label = "Instagram [Test Fixture]"; IsFixture = $true },
    @{ Id = "facebook"; Pkg = "com.facebook.katana"; LaunchCmd = "am start -n com.facebook.katana/.MainActivity"; Label = "Facebook [Test Fixture]"; IsFixture = $true },
    @{ Id = "snapchat"; Pkg = "com.snapchat.android"; LaunchCmd = "am start -n com.snapchat.android/.MainActivity"; Label = "Snapchat [Test Fixture]"; IsFixture = $true }
)

foreach ($p in $platforms) {
    $id = $p.Id
    $pkg = $p.Pkg
    $launch = $p.LaunchCmd
    $label = $p.Label
    Write-Host "`n>>> [REPRODUCTION] Testing $label ($pkg)..."

    $pCase = [pscustomobject]@{
        label = $label
        is_fixture = $p.IsFixture
        cold_start = $null
        vector_b_back = $null
        vector_c_home = $null
        vector_d_recents = $null
    }

    # ----------------------------------------------------
    # Case 0: Cold Start
    # ----------------------------------------------------
    & $adb shell "am force-stop $pkg"
    & $adb shell "input keyevent 3"
    Start-Sleep -Milliseconds 500
    & $adb shell "logcat -c"

    $vidCold = "/sdcard/rep_cold_${id}.mp4"
    Record-CleanVideo $vidCold 6 {
        & $adb shell $launch
        Start-Sleep -Seconds 2
    }
    $localVidCold = "$outDir/rep_cold_${id}.mp4"
    & $adb pull $vidCold $localVidCold 2>$null
    & $adb shell rm $vidCold 2>$null

    $focusCold = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "
    $screenCold = "screen_rep_cold_${id}.png"
    & $adb shell "screencap -p /sdcard/$screenCold"
    & $adb pull "/sdcard/$screenCold" "$outDir/$screenCold" 2>$null
    $logCold = (& $adb shell "logcat -d -s AntiBrainrotA11y:* ActivityTaskManager:*") | Out-String
    Set-Content -Path "$outDir/log_rep_cold_${id}.txt" -Value $logCold

    $blockedCold = ($focusCold -match "BlockingActivity")
    $pCase.cold_start = [pscustomobject]@{
        focused_window = $focusCold
        outcome = if ($blockedCold) { "PASS" } else { "FAIL" }
        recording = "rep_cold_${id}.mp4"
        screenshot = $screenCold
        log_file = "log_rep_cold_${id}.txt"
    }

    # ----------------------------------------------------
    # Case 1: Vector B (Back Button / Relaunch)
    # ----------------------------------------------------
    Write-Host "  -> Reproducing Vector B (Back Relaunch)..."
    & $adb shell "logcat -c"
    $vidB = "/sdcard/rep_vector_b_${id}.mp4"
    $focusB_Before = $null
    $focusB_AfterBack = $null
    $focusB_AfterRelaunch = $null

    Record-CleanVideo $vidB 8 {
        $focusB_Before = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "
        # Press BACK
        & $adb shell "input keyevent 4"
        Start-Sleep -Milliseconds 600
        $focusB_AfterBack = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "
        # Relaunch target
        & $adb shell $launch
        Start-Sleep -Seconds 2
        $focusB_AfterRelaunch = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "
    }
    $localVidB = "$outDir/rep_vector_b_${id}.mp4"
    & $adb pull $vidB $localVidB 2>$null
    & $adb shell rm $vidB 2>$null

    $screenB = "screen_rep_vector_b_${id}.png"
    & $adb shell "screencap -p /sdcard/$screenB"
    & $adb pull "/sdcard/$screenB" "$outDir/$screenB" 2>$null
    $logB = (& $adb shell "logcat -d -s AntiBrainrotA11y:* ActivityTaskManager:*") | Out-String
    Set-Content -Path "$outDir/log_rep_vector_b_${id}.txt" -Value $logB

    $targetInFrontB = ($focusB_AfterRelaunch -match [regex]::Escape($pkg))
    $blockedB = ($focusB_AfterRelaunch -match "BlockingActivity")
    $pCase.vector_b_back = [pscustomobject]@{
        action_sequence = "From BlockingActivity -> KEYCODE_BACK -> wait 600ms -> relaunch target -> wait 2s"
        focus_before = $focusB_Before
        focus_after_back = $focusB_AfterBack
        focus_after_relaunch = $focusB_AfterRelaunch
        target_in_foreground = $targetInFrontB
        blocking_resumed = $blockedB
        outcome = if ($blockedB) { "PASS" } else { "FAIL" }
        recording = "rep_vector_b_${id}.mp4"
        screenshot = $screenB
        log_file = "log_rep_vector_b_${id}.txt"
    }

    # ----------------------------------------------------
    # Case 2: Vector C (Home Button / Reopen)
    # ----------------------------------------------------
    Write-Host "  -> Reproducing Vector C (Home Reopen)..."
    & $adb shell "logcat -c"
    $vidC = "/sdcard/rep_vector_c_${id}.mp4"
    $focusC_AfterHome = $null
    $focusC_AfterReopen = $null

    Record-CleanVideo $vidC 8 {
        # Press HOME
        & $adb shell "input keyevent 3"
        Start-Sleep -Milliseconds 600
        $focusC_AfterHome = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "
        # Reopen target
        & $adb shell $launch
        Start-Sleep -Seconds 2
        $focusC_AfterReopen = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "
    }
    $localVidC = "$outDir/rep_vector_c_${id}.mp4"
    & $adb pull $vidC $localVidC 2>$null
    & $adb shell rm $vidC 2>$null

    $screenC = "screen_rep_vector_c_${id}.png"
    & $adb shell "screencap -p /sdcard/$screenC"
    & $adb pull "/sdcard/$screenC" "$outDir/$screenC" 2>$null
    $logC = (& $adb shell "logcat -d -s AntiBrainrotA11y:* ActivityTaskManager:*") | Out-String
    Set-Content -Path "$outDir/log_rep_vector_c_${id}.txt" -Value $logC

    $targetInFrontC = ($focusC_AfterReopen -match [regex]::Escape($pkg))
    $blockedC = ($focusC_AfterReopen -match "BlockingActivity")
    $pCase.vector_c_home = [pscustomobject]@{
        action_sequence = "From BlockingActivity -> KEYCODE_HOME -> wait 600ms -> reopen target -> wait 2s"
        focus_after_home = $focusC_AfterHome
        focus_after_reopen = $focusC_AfterReopen
        target_in_foreground = $targetInFrontC
        blocking_resumed = $blockedC
        outcome = if ($blockedC) { "PASS" } else { "FAIL" }
        recording = "rep_vector_c_${id}.mp4"
        screenshot = $screenC
        log_file = "log_rep_vector_c_${id}.txt"
    }

    # ----------------------------------------------------
    # Case 3: Vector D (Recents Switcher Return)
    # ----------------------------------------------------
    Write-Host "  -> Reproducing Vector D (Recents Return)..."
    & $adb shell "logcat -c"
    $vidD = "/sdcard/rep_vector_d_${id}.mp4"
    $focusD_AfterRecents = $null

    Record-CleanVideo $vidD 8 {
        # Establish base with MainActivity
        & $adb shell "am start -n com.antibrainrot.app/.MainActivity"
        Start-Sleep -Milliseconds 800
        # Switch to Recents
        & $adb shell "input keyevent 187"
        Start-Sleep -Milliseconds 800
        # Tap center to return to previous task
        & $adb shell "input tap 540 960"
        Start-Sleep -Seconds 2
        $focusD_AfterRecents = (& $adb shell "dumpsys window | grep -E 'mCurrentFocus|topResumedActivity'") -join " "
    }
    $localVidD = "$outDir/rep_vector_d_${id}.mp4"
    & $adb pull $vidD $localVidD 2>$null
    & $adb shell rm $vidD 2>$null

    $screenD = "screen_rep_vector_d_${id}.png"
    & $adb shell "screencap -p /sdcard/$screenD"
    & $adb pull "/sdcard/$screenD" "$outDir/$screenD" 2>$null
    $logD = (& $adb shell "logcat -d -s AntiBrainrotA11y:* ActivityTaskManager:*") | Out-String
    Set-Content -Path "$outDir/log_rep_vector_d_${id}.txt" -Value $logD

    $targetInFrontD = ($focusD_AfterRecents -match [regex]::Escape($pkg))
    $blockedD = ($focusD_AfterRecents -match "BlockingActivity")
    $pCase.vector_d_recents = [pscustomobject]@{
        action_sequence = "Launch MainActivity -> KEYCODE_APP_SWITCH -> tap center -> wait 2s"
        focus_after_recents = $focusD_AfterRecents
        target_in_foreground = $targetInFrontD
        blocking_resumed = $blockedD
        outcome = if ($blockedD) { "PASS" } else { "FAIL" }
        recording = "rep_vector_d_${id}.mp4"
        screenshot = $screenD
        log_file = "log_rep_vector_d_${id}.txt"
    }

    $reproductionData.platform_cases | Add-Member -MemberType NoteProperty -Name $pkg -Value $pCase
    Write-Host "  Completed $($label) - Cold=$($pCase.cold_start.outcome), Back=$($pCase.vector_b_back.outcome), Home=$($pCase.vector_c_home.outcome), Recents=$($pCase.vector_d_recents.outcome)"
}

$reproductionJson = $reproductionData | ConvertTo-Json -Depth 10
Set-Content -Path "$outDir/reproduction_clean_results.json" -Value $reproductionJson
Write-Host "`nAll reproduction runs completed! Evidence saved to $outDir/reproduction_clean_results.json"
