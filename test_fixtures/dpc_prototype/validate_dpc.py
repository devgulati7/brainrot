import os
import subprocess
import time
import json

ADB = r"C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
TARGET_SERIAL = "emulator-5556"
OUT_DIR = r"d:\Documents\GitHub\whatever\brainrot\verification_evidence\dpc_prototype"
DPC_APK = r"d:\Documents\GitHub\whatever\brainrot\test_fixtures\dpc_prototype\dpc_prototype.apk"
FIXTURE_APK = r"d:\Documents\GitHub\whatever\brainrot\test_fixtures\instagram\instagram-fixture.apk"
TARGET_PKG = "com.instagram.android"
DPC_ADMIN = "com.antibrainrot.dpcprototype/.DpcReceiver"
DPC_ACTIVITY = "com.antibrainrot.dpcprototype/.DpcCommandActivity"

os.makedirs(OUT_DIR, exist_ok=True)

def run_adb(args):
    cmd = [ADB, "-s", TARGET_SERIAL] + args
    res = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, encoding="utf-8")
    return res.stdout.strip(), res.stderr.strip(), res.returncode

def main():
    report = {}
    print(f"--- 1. Checking connected devices ---")
    out, _, _ = run_adb(["shell", "getprop", "ro.build.version.release"])
    print(f"Android version: {out}")
    report["android_release"] = out
    assert out == "13", f"Expected Android 13 (API 33), got {out}"

    print(f"--- 2. Installing DPC Prototype & Test Fixture ---")
    out, err, code = run_adb(["install", "-r", DPC_APK])
    print(f"Install DPC: {out} {err}")
    report["install_dpc"] = out

    out, err, code = run_adb(["install", "-r", FIXTURE_APK])
    print(f"Install Fixture: {out} {err}")
    report["install_fixture"] = out

    print(f"--- 3. Provisioning Device Owner ---")
    out, err, code = run_adb(["shell", "dpm", "set-device-owner", DPC_ADMIN])
    print(f"Set DO output: {out}")
    print(f"Set DO err: {err}")
    report["dpm_set_device_owner_output"] = out
    report["dpm_set_device_owner_err"] = err

    # Verify device policy dumpsys
    out, _, _ = run_adb(["shell", "dumpsys", "device_policy"])
    has_do = "admin=ComponentInfo{com.antibrainrot.dpcprototype/com.antibrainrot.dpcprototype.DpcReceiver}" in out
    print(f"DO verified in dumpsys: {has_do}")
    report["do_verified_in_dumpsys"] = has_do

    print(f"--- 4. Suspending {TARGET_PKG} via DPC ---")
    run_adb(["shell", "am", "start", "-n", DPC_ACTIVITY, "--es", "action", "suspend", "--es", "package", TARGET_PKG])
    time.sleep(2)
    suspend_log, _, _ = run_adb(["shell", "cat", "/data/local/tmp/dpc_result.txt"])
    print(f"Suspend log:\n{suspend_log}")
    report["suspend_log"] = suspend_log

    print(f"--- 5. Attempting launch of suspended package ---")
    # First clear focus or go home
    run_adb(["shell", "input", "keyevent", "3"])
    time.sleep(1)
    monkey_out, monkey_err, _ = run_adb(["shell", "monkey", "-p", TARGET_PKG, "-c", "android.intent.category.LAUNCHER", "1"])
    print(f"Monkey output:\n{monkey_out}")
    report["suspended_launch_monkey_out"] = monkey_out
    time.sleep(1)

    focus_suspended, _, _ = run_adb(["shell", "dumpsys", "window"])
    focus_lines = [l.strip() for l in focus_suspended.splitlines() if "mCurrentFocus" in l]
    current_focus_suspended = focus_lines[0] if focus_lines else "UNKNOWN"
    print(f"Current focus during suspended launch: {current_focus_suspended}")
    report["suspended_current_focus"] = current_focus_suspended

    # Capture screenshot
    screen_suspended = os.path.join(OUT_DIR, "screen_dpc_suspended_launch_attempt.png")
    run_adb(["shell", "screencap", "-p", "/data/local/tmp/screen_suspended.png"])
    run_adb(["pull", "/data/local/tmp/screen_suspended.png", screen_suspended])
    print(f"Saved screenshot: {screen_suspended}")
    report["suspended_screenshot"] = screen_suspended

    print(f"--- 6. Unsuspending {TARGET_PKG} via DPC ---")
    run_adb(["shell", "am", "start", "-n", DPC_ACTIVITY, "--es", "action", "unsuspend", "--es", "package", TARGET_PKG])
    time.sleep(2)
    unsuspend_log, _, _ = run_adb(["shell", "cat", "/data/local/tmp/dpc_result.txt"])
    print(f"Unsuspend log:\n{unsuspend_log}")
    report["unsuspend_log"] = unsuspend_log

    print(f"--- 7. Attempting launch of unsuspended package ---")
    monkey_unsuspend_out, _, _ = run_adb(["shell", "monkey", "-p", TARGET_PKG, "-c", "android.intent.category.LAUNCHER", "1"])
    print(f"Monkey output unsuspended:\n{monkey_unsuspend_out}")
    report["unsuspended_launch_monkey_out"] = monkey_unsuspend_out
    time.sleep(2)

    focus_unsuspended, _, _ = run_adb(["shell", "dumpsys", "window"])
    focus_lines2 = [l.strip() for l in focus_unsuspended.splitlines() if "mCurrentFocus" in l]
    current_focus_unsuspended = focus_lines2[0] if focus_lines2 else "UNKNOWN"
    print(f"Current focus during unsuspended launch: {current_focus_unsuspended}")
    report["unsuspended_current_focus"] = current_focus_unsuspended

    # Capture screenshot
    screen_unsuspended = os.path.join(OUT_DIR, "screen_dpc_unsuspended_launch.png")
    run_adb(["shell", "screencap", "-p", "/data/local/tmp/screen_unsuspended.png"])
    run_adb(["pull", "/data/local/tmp/screen_unsuspended.png", screen_unsuspended])
    print(f"Saved screenshot: {screen_unsuspended}")
    report["unsuspended_screenshot"] = screen_unsuspended

    with open(os.path.join(OUT_DIR, "dpc_prototype_validation_results.json"), "w", encoding="utf-8") as f:
        json.dump(report, f, indent=2)

    print("--- DPC VALIDATION COMPLETE ---")

if __name__ == "__main__":
    main()
