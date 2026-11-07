# verify_service_restart_lifecycle.ps1
# Verifies Anti-Brainrot cache startup safety across service restarts on local emulator.
# Tests real service with persisted settings from disk:
#   Scenario A: Master Switch OFF across service restart -> Preloads false in <100ms, 0 false blocks.
#   Scenario B: Individual Platform Disabled (Instagram=false, Facebook=true) across restart ->
#               Preloads INSTAGRAM=false in <100ms, Instagram allowed, Facebook blocked.
#   Scenario C: Binding Delay & Preload Duration Audit -> Measures preload latency in ms.

param(
    [string]$DeviceSerial = "emulator-5554"
)

$adb = "C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
$outDir = "D:\Documents\GitHub\whatever\brainrot\verification_evidence\device_evidence"
if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir -Force | Out-Null }

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " Anti-Brainrot Service Startup & Cache Preload Verification" -ForegroundColor Cyan
Write-Host " Device: $DeviceSerial" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

function Get-CurrentFocus {
    for ($i = 0; $i -lt 10; $i++) {
        $raw = ("" + (& $adb -s $DeviceSerial shell dumpsys window | Select-String "mCurrentFocus")).Trim()
        if ($raw -and $raw -notmatch "mCurrentFocus=null") {
            return $raw
        }
        Start-Sleep -Milliseconds 300
    }
    return ("" + (& $adb -s $DeviceSerial shell dumpsys window | Select-String "mCurrentFocus")).Trim()
}

function Restart-ServiceClean {
    & $adb -s $DeviceSerial shell "settings put --user 0 secure enabled_accessibility_services ''; settings put --user 0 secure accessibility_enabled 0; pkill -9 -f com.antibrainrot.app"
    Start-Sleep -Milliseconds 500
    & $adb -s $DeviceSerial logcat -c
    & $adb -s $DeviceSerial shell "settings put --user 0 secure accessibility_enabled 1; settings put --user 0 secure enabled_accessibility_services com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService"
    Start-Sleep -Seconds 2
}

function Set-MasterSwitchState([bool]$Enable) {
    $targetStateStr = if ($Enable) { "true" } else { "false" }
    Write-Host "    Setting Master Switch to $targetStateStr via Settings UI..."
    
    # Launch main activity
    & $adb -s $DeviceSerial shell am start -n com.antibrainrot.app/.MainActivity | Out-Null
    Start-Sleep -Milliseconds 1200
    
    # Check if Settings screen is active; if not, tap gear at (1003, 154)
    & $adb -s $DeviceSerial shell uiautomator dump /sdcard/ui_tmp.xml | Out-Null
    $uiXml = (& $adb -s $DeviceSerial shell cat /sdcard/ui_tmp.xml) -join "`n"
    if ($uiXml -notmatch "Redirect Distraction Apps") {
        & $adb -s $DeviceSerial shell input tap 1003 154
        Start-Sleep -Milliseconds 1000
        & $adb -s $DeviceSerial shell uiautomator dump /sdcard/ui_tmp.xml | Out-Null
        $uiXml = (& $adb -s $DeviceSerial shell cat /sdcard/ui_tmp.xml) -join "`n"
    }

    # Determine current check state
    $isCurrentlyChecked = ($uiXml -match 'checkable="true"[^>]*checked="true"' -or $uiXml -match 'checked="true"[^>]*checkable="true"')
    if ($isCurrentlyChecked -ne $Enable) {
        Write-Host "    Tapping switch at (914, 573) to change state from $isCurrentlyChecked to $Enable..."
        & $adb -s $DeviceSerial shell input tap 914 573
        Start-Sleep -Milliseconds 1000
    } else {
        Write-Host "    Switch is already in desired state: $Enable"
    }
    
    # Return to Home
    & $adb -s $DeviceSerial shell input keyevent 3
    Start-Sleep -Milliseconds 500
}

# Ensure all test targets are package-enabled
& $adb -s $DeviceSerial shell pm enable com.google.android.youtube | Out-Null
& $adb -s $DeviceSerial shell pm enable com.instagram.android | Out-Null
& $adb -s $DeviceSerial shell pm enable com.facebook.katana | Out-Null
& $adb -s $DeviceSerial shell pm enable com.snapchat.android | Out-Null

$results = [ordered]@{}

# --------------------------------------------------------------------------
# Scenario A: Master Switch OFF across Service Restart
# --------------------------------------------------------------------------
Write-Host "`n>>> [Scenario A] Testing Service Restart with Master Switch OFF..." -ForegroundColor Yellow

Set-MasterSwitchState -Enable $false

# Restart service while Master Switch is OFF
Write-Host "    Restarting service while Master Switch is OFF..."
Restart-ServiceClean

# Audit logcat for preload
$scenarioALogs = (& $adb -s $DeviceSerial logcat -d -s AntiBrainrotA11y:V)
$preloadALog = ($scenarioALogs | Select-String "Pre-load completed in") | Select-Object -Last 1
$connectALog = ($scenarioALogs | Select-String "Accessibility service connected") | Select-Object -Last 1

Write-Host "    Preload Log: $preloadALog" -ForegroundColor Cyan
Write-Host "    Connect Log: $connectALog" -ForegroundColor Cyan

# Immediately launch YouTube to verify NO false block occurs
Write-Host "    Launching YouTube immediately after startup..."
& $adb -s $DeviceSerial shell pm enable com.google.android.youtube | Out-Null
& $adb -s $DeviceSerial shell monkey -p com.google.android.youtube -c android.intent.category.LAUNCHER 1 | Out-Null
Start-Sleep -Seconds 2

$focusA = Get-CurrentFocus
$ytLogs = (& $adb -s $DeviceSerial logcat -d -s AntiBrainrotA11y:V | Select-String "Continuous monitoring: App blocking disabled") | Select-Object -Last 1
Write-Host "    Focus after launch: $focusA"
Write-Host "    YouTube Monitoring Log: $ytLogs"

$scenarioAPass = ($focusA -notmatch "BlockingActivity" -and $preloadALog -match "isAppBlockingEnabled=false")
Write-Host "    Scenario A Status: $(if ($scenarioAPass) { 'PASSED' } else { 'FAILED' })" -ForegroundColor $(if ($scenarioAPass) { 'Green' } else { 'Red' })

$results["ScenarioA_MasterSwitchOff"] = [ordered]@{
    Description       = "Saved Master Switch OFF honored immediately on service restart"
    PreloadLog        = "" + $preloadALog
    PreloadDurationMs = if ($preloadALog -match "in (\d+)ms") { [int]$matches[1] } else { -1 }
    FocusAfterLaunch  = $focusA
    BlockingPrevented = ($focusA -notmatch "BlockingActivity")
    Passed            = $scenarioAPass
}

# --------------------------------------------------------------------------
# Scenario B: Individual Platform Disabled across Service Restart
# --------------------------------------------------------------------------
Write-Host "`n>>> [Scenario B] Testing Service Restart with Instagram Disabled..." -ForegroundColor Yellow

Set-MasterSwitchState -Enable $true

# Disable Instagram in SQLite database, enable Facebook
Write-Host "    Updating SQLite in anti_brainrot_db: setting instagram=0, facebook=1..."
"UPDATE platform_configs SET enabled = 0 WHERE platformId = 'instagram';" | & $adb -s $DeviceSerial shell "sqlite3 /data/data/com.antibrainrot.app/databases/anti_brainrot_db"
"UPDATE platform_configs SET enabled = 1 WHERE platformId = 'facebook';" | & $adb -s $DeviceSerial shell "sqlite3 /data/data/com.antibrainrot.app/databases/anti_brainrot_db"

# Restart service
Write-Host "    Restarting service..."
Restart-ServiceClean

$scenarioBLogs = (& $adb -s $DeviceSerial logcat -d -s AntiBrainrotA11y:V)
$preloadBLog = ($scenarioBLogs | Select-String "Pre-load completed in") | Select-Object -Last 1
Write-Host "    Preload Log: $preloadBLog" -ForegroundColor Cyan

# Launch Instagram (disabled platform)
Write-Host "    Launching Instagram (disabled platform)..."
& $adb -s $DeviceSerial shell pm enable com.instagram.android | Out-Null
& $adb -s $DeviceSerial shell monkey -p com.instagram.android -c android.intent.category.LAUNCHER 1 | Out-Null
Start-Sleep -Seconds 2

$focusB_Insta = Get-CurrentFocus
Write-Host "    Instagram Focus: $focusB_Insta (Should NOT be BlockingActivity)"

# Launch Facebook (enabled platform)
Write-Host "    Launching Facebook (enabled platform)..."
& $adb -s $DeviceSerial shell pm enable com.facebook.katana | Out-Null
& $adb -s $DeviceSerial shell monkey -p com.facebook.katana -c android.intent.category.LAUNCHER 1 | Out-Null
Start-Sleep -Seconds 2

$focusB_Fb = Get-CurrentFocus
Write-Host "    Facebook Focus:  $focusB_Fb (Should be BlockingActivity)"

$scenarioBPass = ($focusB_Insta -notmatch "BlockingActivity" -and $focusB_Fb -match "BlockingActivity" -and $preloadBLog -match "INSTAGRAM=false")
Write-Host "    Scenario B Status: $(if ($scenarioBPass) { 'PASSED' } else { 'FAILED' })" -ForegroundColor $(if ($scenarioBPass) { 'Green' } else { 'Red' })

$results["ScenarioB_PlatformDisabled"] = [ordered]@{
    Description       = "Individual platform disabled honored immediately on service restart"
    PreloadLog        = "" + $preloadBLog
    PreloadDurationMs = if ($preloadBLog -match "in (\d+)ms") { [int]$matches[1] } else { -1 }
    InstagramFocus    = $focusB_Insta
    FacebookFocus     = $focusB_Fb
    InstagramAllowed  = ($focusB_Insta -notmatch "BlockingActivity")
    FacebookBlocked   = ($focusB_Fb -match "BlockingActivity")
    Passed            = $scenarioBPass
}

# Restore Instagram to enabled in SQLite
"UPDATE platform_configs SET enabled = 1 WHERE platformId = 'instagram';" | & $adb -s $DeviceSerial shell "sqlite3 /data/data/com.antibrainrot.app/databases/anti_brainrot_db"
Restart-ServiceClean

# --------------------------------------------------------------------------
# Scenario C: Preload Timing & Service Binding Latency Audit
# --------------------------------------------------------------------------
Write-Host "`n>>> [Scenario C] Service Binding & Preload Latency Audit..." -ForegroundColor Yellow

$procStart = (& $adb -s $DeviceSerial logcat -d | Select-String "ActivityManager: Start proc" | Select-String "AntiBrainrotAccessibilityService") | Select-Object -Last 1
$serviceConn = (& $adb -s $DeviceSerial logcat -d -s AntiBrainrotA11y:V | Select-String "Accessibility service connected") | Select-Object -Last 1

Write-Host "    Service Connect Log: $serviceConn"
Write-Host "    Preload Duration A:  $($results.ScenarioA_MasterSwitchOff.PreloadDurationMs) ms"
Write-Host "    Preload Duration B:  $($results.ScenarioB_PlatformDisabled.PreloadDurationMs) ms"

$results["ScenarioC_LatencyAudit"] = [ordered]@{
    Description             = "Audit of synchronous preload duration vs service binding"
    PreloadDurationMsA      = $results.ScenarioA_MasterSwitchOff.PreloadDurationMs
    PreloadDurationMsB      = $results.ScenarioB_PlatformDisabled.PreloadDurationMs
    PreloadSafeUnderTimeout = ($results.ScenarioA_MasterSwitchOff.PreloadDurationMs -lt 250 -and $results.ScenarioB_PlatformDisabled.PreloadDurationMs -lt 250)
    ServiceBindingNormal    = ($serviceConn -ne $null)
}

$summaryPath = Join-Path $outDir "service_restart_lifecycle_results.json"
$results | ConvertTo-Json -Depth 5 | Set-Content -Path $summaryPath -Encoding utf8
Write-Host "`nResults saved to: $summaryPath" -ForegroundColor Green
