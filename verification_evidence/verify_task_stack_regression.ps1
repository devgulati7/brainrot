# verify_task_stack_regression.ps1
# Repeatable task-stack regression check for Anti-Brainrot Android app.
# Evaluates Android task-stack behavior across:
#   - Vector B: Back navigation from BlockingActivity -> Return to Home -> Relaunch target
#   - Vector C: Home key from BlockingActivity -> Return to Home -> Reopen target
#   - Vector D: Recents overview (KEYCODE_APP_SWITCH) -> Select target from Recents UI (tap 540 800)
#
# Asserts:
#   1. Waits up to 5000ms for initial BlockingActivity; aborts with INITIAL_LAUNCH_FAILURE if timeout.
#   2. Target distraction app NEVER becomes foreground or displays unprotected content.
#   3. Records per-attempt screen recording (MP4), extracts frames (ffmpeg), audits visual vs window exposure.
#   4. Distinguishes Visual Exposure from Target Window Exposure.
#   5. Produces structured per-attempt JSON in task_stack_regression_results.json.

param(
    [string]$DeviceSerial = "emulator-5554",
    [int]$AttemptsPerVector = 3
)

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$pythonRunner = Join-Path $scriptDir "run_task_stack_regression.py"

python $pythonRunner
