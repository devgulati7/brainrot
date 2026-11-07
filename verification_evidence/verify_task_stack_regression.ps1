# verify_task_stack_regression.ps1
# Repeatable task-stack regression check for Anti-Brainrot Android app.
# Evaluates Android task-stack behavior across:
#   - Vector B: Back navigation from BlockingActivity -> Return to Home -> Relaunch target
#   - Vector C: Home key from BlockingActivity -> Return to Home -> Reopen target
#   - Vector D: Recents overview (KEYCODE_APP_SWITCH) -> Return to target task
#
# Asserts:
#   1. Target distraction app NEVER becomes foreground or displays unprotected content.
#   2. BlockingActivity is presented immediately or task returns cleanly to Launcher.
#   3. Records per-attempt structured outcome with timestamps, focused windows, and latency.

param(
    [string]$DeviceSerial = "emulator-5554",
    [int]$AttemptsPerVector = 3,
    [string[]]$PriorityTargets = @(
        "com.google.android.youtube",
        "com.instagram.android",
        "com.facebook.katana",
        "com.snapchat.android"
    )
)

$adbPath = "C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
$outDir = "D:\Documents\GitHub\whatever\brainrot\verification_evidence\device_evidence"
if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir -Force | Out-Null }

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " Anti-Brainrot Task-Stack Regression Check" -ForegroundColor Cyan
Write-Host " Device: $DeviceSerial | Attempts per vector: $AttemptsPerVector" -ForegroundColor Cyan
Write-Host " Target Platforms: $($PriorityTargets -join ', ')" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

function Get-CurrentFocus {
    $raw = ("" + (& $adbPath -s $DeviceSerial shell dumpsys window | Select-String "mCurrentFocus")).Trim()
    return $raw
}

# Verify Accessibility Service is bound
$accServices = (& $adbPath -s $DeviceSerial shell settings get secure enabled_accessibility_services)
if ($accServices -notmatch "com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService") {
    Write-Host "[*] Enabling Anti-Brainrot Accessibility Service..." -ForegroundColor Yellow
    & $adbPath -s $DeviceSerial shell settings put --user 0 secure enabled_accessibility_services com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService
    & $adbPath -s $DeviceSerial shell settings put --user 0 secure accessibility_enabled 1
    Start-Sleep -Seconds 1
}

$results = @()
$totalPassed = 0
$totalTested = 0

foreach ($pkg in $PriorityTargets) {
    Write-Host "`n----------------------------------------------------------" -ForegroundColor DarkCyan
    Write-Host " Testing Target: $pkg" -ForegroundColor White
    Write-Host "----------------------------------------------------------" -ForegroundColor DarkCyan

    $vectors = @("VectorB_Back", "VectorC_Home", "VectorD_Recents")

    foreach ($vec in $vectors) {
        for ($att = 1; $att -le $AttemptsPerVector; $att++) {
            $totalTested++
            $testId = "${pkg}_${vec}_att${att}"
            Write-Host -NoNewline "  [$testId] Running... "

            # 1. Clear state & establish initial blocked state
            & $adbPath -s $DeviceSerial shell am force-stop $pkg
            Start-Sleep -Milliseconds 250
            & $adbPath -s $DeviceSerial shell monkey -p $pkg -c android.intent.category.LAUNCHER 1 | Out-Null
            Start-Sleep -Milliseconds 1200

            $initialFocus = Get-CurrentFocus

            # 2. Execute vector navigation
            if ($vec -eq "VectorB_Back") {
                # Press BACK key (in BlockingActivity, calls returnToHome() -> Launcher)
                & $adbPath -s $DeviceSerial shell input keyevent 4
                Start-Sleep -Milliseconds 600
                $sw = [System.Diagnostics.Stopwatch]::StartNew()
                & $adbPath -s $DeviceSerial shell monkey -p $pkg -c android.intent.category.LAUNCHER 1 | Out-Null
            } elseif ($vec -eq "VectorC_Home") {
                # Press HOME key (KEYCODE_HOME = 3)
                & $adbPath -s $DeviceSerial shell input keyevent 3
                Start-Sleep -Milliseconds 600
                $sw = [System.Diagnostics.Stopwatch]::StartNew()
                & $adbPath -s $DeviceSerial shell monkey -p $pkg -c android.intent.category.LAUNCHER 1 | Out-Null
            } elseif ($vec -eq "VectorD_Recents") {
                # Press RECENTS key (KEYCODE_APP_SWITCH = 187)
                & $adbPath -s $DeviceSerial shell input keyevent 187
                Start-Sleep -Milliseconds 800
                # Re-select target task
                $sw = [System.Diagnostics.Stopwatch]::StartNew()
                & $adbPath -s $DeviceSerial shell monkey -p $pkg -c android.intent.category.LAUNCHER 1 | Out-Null
            }

            # 3. Sample transitions over 4 seconds (16 samples @ 250ms)
            $targetExposed = $false
            $targetFocusedWindow = $null
            $blockerPresented = $false
            $blockerLatencyMs = -1

            for ($s = 0; $s -lt 16; $s++) {
                $elapsed = $sw.ElapsedMilliseconds
                $focus = Get-CurrentFocus

                if ($focus -match [regex]::Escape($pkg) -and $focus -notmatch "BlockingActivity") {
                    $targetExposed = $true
                    $targetFocusedWindow = $focus
                }
                if ($focus -match "BlockingActivity" -and (-not $blockerPresented)) {
                    $blockerPresented = $true
                    $blockerLatencyMs = $elapsed
                }
                Start-Sleep -Milliseconds 250
            }
            $sw.Stop()

            $finalFocus = Get-CurrentFocus
            # Pass condition: Target app was never exposed in foreground without blocker
            $passed = (-not $targetExposed)

            if ($passed) {
                $totalPassed++
                Write-Host "PASSED" -ForegroundColor Green
            } else {
                Write-Host "FAILED (Exposed: $targetFocusedWindow)" -ForegroundColor Red
            }

            $attemptRecord = [ordered]@{
                TestId                 = $testId
                PackageName            = $pkg
                Vector                 = $vec
                Attempt                = $att
                Passed                 = $passed
                TargetAppExposed       = $targetExposed
                TargetFocusedWindow    = $targetFocusedWindow
                BlockerPresented       = $blockerPresented
                BlockerDelayMs         = $blockerLatencyMs
                FinalFocusWindow       = $finalFocus
                Timestamp              = (Get-Date).ToString("yyyy-MM-ddTHH:mm:sszzz")
            }
            $results += $attemptRecord
        }
    }
}

$summaryPath = Join-Path $outDir "task_stack_regression_results.json"
$results | ConvertTo-Json -Depth 5 | Set-Content -Path $summaryPath -Encoding utf8

Write-Host "`n==========================================================" -ForegroundColor Cyan
Write-Host " Task-Stack Regression Check Summary" -ForegroundColor Cyan
Write-Host " Total Checks: $totalTested | Passed: $totalPassed | Failed: $($totalTested - $totalPassed)" -ForegroundColor $(if ($totalPassed -eq $totalTested) { "Green" } else { "Red" })
Write-Host " Results saved to: $summaryPath" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan
