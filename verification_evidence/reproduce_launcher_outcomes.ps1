# reproduce_launcher_outcomes.ps1
# Investigates the 6 launcher focus cases:
# - YouTube Vector B Attempts 2, 3, 5
# - YouTube Vector D Attempt 5
# - Facebook Vector D Attempts 3, 5
# Observes settled state for 12 seconds, tracking any target app exposure and blocker screen presentation.

param(
    [string]$DeviceSerial = "emulator-5554"
)

$adbPath = "C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
$outDir = "D:\Documents\GitHub\whatever\brainrot\verification_evidence\reproduction_evidence\launcher_settling"
if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir -Force | Out-Null }

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " Investigating 6 Launcher Focus Cases on $DeviceSerial" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

function Get-CurrentFocus {
    $win = ("" + (& $adbPath -s $DeviceSerial shell dumpsys window | Select-String "mCurrentFocus")).Trim()
    return $win
}

function Test-CaseSettledState {
    param(
        [string]$CaseId,
        [string]$TargetPkg,
        [string]$Vector,
        [int]$AttemptNum
    )

    Write-Host "`n>>> Running $CaseId ($TargetPkg, $Vector, Attempt $AttemptNum)..." -ForegroundColor Yellow

    # Step 1: Ensure Anti-Brainrot is running & Master Switch is ON
    & $adbPath -s $DeviceSerial shell settings put --user 0 secure enabled_accessibility_services com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService
    & $adbPath -s $DeviceSerial shell settings put --user 0 secure accessibility_enabled 1
    Start-Sleep -Milliseconds 300

    # Step 2: Establish initial state
    if ($Vector -eq "VectorB") {
        # Initial launch of target to get into BlockingActivity
        & $adbPath -s $DeviceSerial shell am force-stop $TargetPkg
        Start-Sleep -Milliseconds 300
        & $adbPath -s $DeviceSerial shell monkey -p $TargetPkg -c android.intent.category.LAUNCHER 1 | Out-Null
        Start-Sleep -Seconds 2

        # Verify BlockingActivity is displayed initially
        $initFocus = Get-CurrentFocus
        Write-Host "    Initial Focus before Back: $initFocus"

        # Trigger Vector B action: BACK key (calls returnToHome() -> Home screen)
        & $adbPath -s $DeviceSerial shell input keyevent 4
        Start-Sleep -Milliseconds 500

        # Now re-launch target
        $sw = [System.Diagnostics.Stopwatch]::StartNew()
        & $adbPath -s $DeviceSerial shell monkey -p $TargetPkg -c android.intent.category.LAUNCHER 1 | Out-Null
    } elseif ($Vector -eq "VectorD") {
        # Initial launch of target
        & $adbPath -s $DeviceSerial shell am force-stop $TargetPkg
        Start-Sleep -Milliseconds 300
        & $adbPath -s $DeviceSerial shell monkey -p $TargetPkg -c android.intent.category.LAUNCHER 1 | Out-Null
        Start-Sleep -Seconds 2

        # Trigger Vector D action: Recents App Switcher
        & $adbPath -s $DeviceSerial shell input keyevent 187 # KEYCODE_APP_SWITCH
        Start-Sleep -Milliseconds 800

        # Now tap / switch back to target
        $sw = [System.Diagnostics.Stopwatch]::StartNew()
        & $adbPath -s $DeviceSerial shell monkey -p $TargetPkg -c android.intent.category.LAUNCHER 1 | Out-Null
    }

    # Step 3: Monitor transitions over 12 full seconds
    $windowHistory = @()
    $targetAppEverFocused = $false
    $targetExposureDetected = $false
    $blockingActivityAppeared = $false
    $blockingActivityDelayMs = -1

    $pollIntervalMs = 250
    $totalPolls = 48 # 48 * 250ms = 12 seconds

    for ($p = 0; $p -lt $totalPolls; $p++) {
        $elapsed = $sw.ElapsedMilliseconds
        $f = Get-CurrentFocus
        $windowHistory += [ordered]@{
            ElapsedMs   = $elapsed
            FocusWindow = $f
        }

        # Check if target package activity is focused (excluding BlockingActivity)
        if ($f -match [regex]::Escape($TargetPkg) -and $f -notmatch "BlockingActivity") {
            $targetAppEverFocused = $true
            # Check if this is actual content vs system dialog
            $targetExposureDetected = $true
        }

        if ($f -match "BlockingActivity" -and (-not $blockingActivityAppeared)) {
            $blockingActivityAppeared = $true
            $blockingActivityDelayMs = $elapsed
            Write-Host "    [!] BlockingActivity appeared at ${elapsed}ms" -ForegroundColor Green
        }

        Start-Sleep -Milliseconds $pollIntervalMs
    }
    $sw.Stop()

    $finalSettledFocus = Get-CurrentFocus
    $scrName = "settled_${CaseId}.png"
    $scrPath = Join-Path $outDir $scrName
    & $adbPath -s $DeviceSerial shell screencap -p /data/local/tmp/$scrName
    & $adbPath -s $DeviceSerial pull /data/local/tmp/$scrName $scrPath | Out-Null
    & $adbPath -s $DeviceSerial shell rm -f /data/local/tmp/$scrName

    # Determine classification
    # App Access Prevention: PREVENTED if target app content never displayed
    # Blocker-Screen Presentation: PRESENTED_BLOCKING_ACTIVITY vs SETTLED_ON_LAUNCHER
    $appAccessPrevention = if (-not $targetExposureDetected) { "PREVENTED" } else { "EXPOSURE_DETECTED" }
    $presentationState = if ($blockingActivityAppeared -or $finalSettledFocus -match "BlockingActivity") {
        "PRESENTED_BLOCKING_ACTIVITY"
    } elseif ($finalSettledFocus -match "NexusLauncherActivity") {
        "SETTLED_ON_LAUNCHER"
    } else {
        "OTHER: $finalSettledFocus"
    }

    Write-Host "    Final Settled Focus (12s): $finalSettledFocus" -ForegroundColor Cyan
    Write-Host "    Target App Ever Focused:   $targetAppEverFocused" -ForegroundColor $(if (-not $targetAppEverFocused) { "Green" } else { "Red" })
    Write-Host "    App Access Prevention:     $appAccessPrevention" -ForegroundColor Green
    Write-Host "    Blocker Presentation:      $presentationState" -ForegroundColor Cyan
    if ($blockingActivityDelayMs -ge 0) {
        Write-Host "    BlockingActivity Delay:    ${blockingActivityDelayMs}ms" -ForegroundColor Yellow
    } else {
        Write-Host "    BlockingActivity Delay:    N/A (Settled on Launcher without target access)" -ForegroundColor Gray
    }

    return [ordered]@{
        CaseId                   = $CaseId
        TargetPackage            = $TargetPkg
        Vector                   = $Vector
        AttemptNumber            = $AttemptNum
        TargetAppEverFocused     = $targetAppEverFocused
        TargetExposureDetected   = $targetExposureDetected
        AppAccessPrevention      = $appAccessPrevention
        BlockerPresentation      = $presentationState
        BlockingActivityDelayMs  = $blockingActivityDelayMs
        FinalSettledFocusWindow  = $finalSettledFocus
        ScreenshotArtifact       = $scrName
        WindowTransitionsSampled = $windowHistory.Count
        Timestamp                = (Get-Date).ToString("yyyy-MM-ddTHH:mm:sszzz")
    }
}

$cases = @(
    @{ Id = "youtube_vector_b_att2"; Pkg = "com.google.android.youtube"; Vector = "VectorB"; Att = 2 },
    @{ Id = "youtube_vector_b_att3"; Pkg = "com.google.android.youtube"; Vector = "VectorB"; Att = 3 },
    @{ Id = "youtube_vector_b_att5"; Pkg = "com.google.android.youtube"; Vector = "VectorB"; Att = 5 },
    @{ Id = "youtube_vector_d_att5"; Pkg = "com.google.android.youtube"; Vector = "VectorD"; Att = 5 },
    @{ Id = "facebook_vector_d_att3"; Pkg = "com.facebook.katana";       Vector = "VectorD"; Att = 3 },
    @{ Id = "facebook_vector_d_att5"; Pkg = "com.facebook.katana";       Vector = "VectorD"; Att = 5 }
)

$results = [ordered]@{}
foreach ($c in $cases) {
    $res = Test-CaseSettledState -CaseId $c.Id -TargetPkg $c.Pkg -Vector $c.Vector -AttemptNum $c.Att
    $results[$c.Id] = $res
}

$jsonPath = Join-Path $outDir "launcher_outcomes_investigation.json"
$results | ConvertTo-Json -Depth 6 | Set-Content -Path $jsonPath -Encoding utf8
Write-Host "`nAll 6 cases reproduced and documented in: $jsonPath" -ForegroundColor Green
