# Anti-Brainrot Physical Device Acceptance Test Runner (Reconciled v2.0)
# Executes verification_evidence/PHYSICAL_DEVICE_ACCEPTANCE_CHECKLIST.md against a connected physical device.
# Usage: .\run_physical_device_tests.ps1 [-DeviceSerial <serial>] [-SkipVideo]

param(
    [string]$DeviceSerial = "",
    [switch]$SkipVideo = $false
)

$runnerPath = Join-Path (Split-Path -Parent $MyInvocation.MyCommand.Path) "run_acceptance_tests.ps1"
if (-not (Test-Path $runnerPath)) {
    Write-Error "Runner script not found at $runnerPath"
    exit 1
}

# Auto-detect device if none specified
$adbPath = "C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
if ([string]::IsNullOrWhiteSpace($DeviceSerial)) {
    $rawList = & $adbPath devices
    $lines = $rawList -split "`r?`n"
    foreach ($line in $lines) {
        if ($line -match "^\s*([a-zA-Z0-9_\.:-]+)\s+device\b") {
            $DeviceSerial = $Matches[1]
            break
        }
    }
}

if ([string]::IsNullOrWhiteSpace($DeviceSerial)) {
    Write-Host "[!] No device or emulator detected via ADB." -ForegroundColor Red
    exit 1
}

& $runnerPath -DeviceSerial $DeviceSerial -SkipVideo:$SkipVideo
