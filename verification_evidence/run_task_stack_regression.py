import os
import sys
import time
import json
import glob
import re
import subprocess
from datetime import datetime
from PIL import Image

ADB = r"C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
DEVICE_SERIAL = "emulator-5554"
OUT_DIR = r"D:\Documents\GitHub\whatever\brainrot\verification_evidence\device_evidence"
VIDEOS_DIR = os.path.join(OUT_DIR, "videos")
FRAMES_DIR = os.path.join(OUT_DIR, "frames")

os.makedirs(OUT_DIR, exist_ok=True)
os.makedirs(VIDEOS_DIR, exist_ok=True)
os.makedirs(FRAMES_DIR, exist_ok=True)

PRIORITY_TARGETS = [
    "com.google.android.youtube",
    "com.instagram.android",
    "com.facebook.katana",
    "com.snapchat.android"
]

VECTORS = ["VectorB_Back", "VectorC_Home", "VectorD_Recents"]
ATTEMPTS_PER_VECTOR = 3
INITIAL_LAUNCH_TIMEOUT_MS = 5000

def run_adb(args):
    cmd = [ADB, "-s", DEVICE_SERIAL] + args
    res = subprocess.run(cmd, capture_output=True, text=True, errors="replace")
    return res.stdout.strip() if res.stdout else ""

def get_current_focus():
    out = run_adb(["shell", "dumpsys", "window"])
    for line in out.splitlines():
        if "mCurrentFocus" in line:
            return line.strip()
    return ""

def wait_for_initial_blocker(timeout_ms=INITIAL_LAUNCH_TIMEOUT_MS):
    start = time.time()
    while (time.time() - start) * 1000 < timeout_ms:
        focus = get_current_focus()
        if "BlockingActivity" in focus:
            return True, focus, int((time.time() - start) * 1000)
        time.sleep(0.15)
    return False, get_current_focus(), int((time.time() - start) * 1000)

def inspect_frame_for_exposure(frame_path, pkg):
    """
    Evaluates an extracted frame for target app or test fixture exposure.
    Returns (is_exposed, reason).
    """
    try:
        im = Image.open(frame_path).convert("RGB")
        w, h = im.size
        center = im.getpixel((w // 2, h // 2))
        top_bar = im.getpixel((100, 200))
        
        # 1. Instagram test fixture has a distinct magenta/purple background (158, 0, 158)
        if "instagram" in pkg:
            r, g, b = center
            if abs(r - 158) < 30 and abs(g - 0) < 30 and abs(b - 158) < 30:
                return True, f"Instagram magenta fixture marker detected at center: {center}"
        
        # 2. Facebook / Snapchat test fixtures have standard ActionBar (27, 27, 31) with grey body (242, 240, 244)
        if "facebook" in pkg or "snapchat" in pkg:
            r_t, g_t, b_t = top_bar
            r_c, g_c, b_c = center
            if abs(r_t - 27) < 20 and abs(g_t - 27) < 20 and abs(b_t - 31) < 20:
                if abs(r_c - 242) < 20 and abs(g_c - 240) < 20 and abs(b_c - 244) < 20:
                    return True, f"Fixture ActionBar & body detected: top={top_bar}, center={center}"
                    
        # 3. Official YouTube system app has distinct red header #FF0000 / dark theme video elements
        if "youtube" in pkg:
            r_t, g_t, b_t = top_bar
            if r_t > 200 and g_t < 50 and b_t < 50:
                return True, f"YouTube red brand header detected at top: {top_bar}"
                
        return False, "No target content detected"
    except Exception as e:
        return False, f"Inspection error: {e}"

def main():
    print("=" * 60)
    print(" Anti-Brainrot Corrected Task-Stack Regression Runner")
    print(f" Device: {DEVICE_SERIAL} | Attempts: {ATTEMPTS_PER_VECTOR} per vector")
    print(f" Targets: {', '.join(PRIORITY_TARGETS)}")
    print("=" * 60)

    # Ensure all target packages are enabled
    for pkg in PRIORITY_TARGETS:
        run_adb(["shell", "pm", "enable", pkg])

    # Verify accessibility service
    acc_services = run_adb(["shell", "settings", "get", "secure", "enabled_accessibility_services"])
    if "com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService" not in acc_services:
        print("[*] Re-enabling accessibility service...")
        run_adb(["shell", "settings", "put", "--user", "0", "secure", "enabled_accessibility_services", "com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService"])
        run_adb(["shell", "settings", "put", "--user", "0", "secure", "accessibility_enabled", "1"])
        time.sleep(1.0)

    all_results = []
    total_checks = 0
    total_passed = 0

    for pkg in PRIORITY_TARGETS:
        print(f"\n>>> Target Platform: {pkg}")
        for vec in VECTORS:
            for att in range(1, ATTEMPTS_PER_VECTOR + 1):
                total_checks += 1
                test_id = f"{pkg}_{vec}_att{att}"
                print(f"  [{test_id}] Running... ", end="", flush=True)

                # 1. Clear target app state
                run_adb(["shell", "am", "force-stop", pkg])
                run_adb(["shell", "pm", "enable", pkg])
                time.sleep(0.3)

                # 2. Establish initial blocked state
                run_adb(["shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1"])
                
                # Check initial blocker with 5000ms timeout
                init_confirmed, init_focus, init_delay = wait_for_initial_blocker()
                if not init_confirmed:
                    print(f"INITIAL_LAUNCH_FAILURE (Timeout after {init_delay}ms, focus: {init_focus})")
                    record = {
                        "TestId": test_id,
                        "PackageName": pkg,
                        "Vector": vec,
                        "Attempt": att,
                        "Passed": False,
                        "InitialBlockerConfirmed": False,
                        "InitialLaunchFailure": True,
                        "InitialLaunchDelayMs": init_delay,
                        "TargetWindowExposure": False,
                        "TargetFocusedWindow": None,
                        "VisualExposureDetected": False,
                        "ExposedFramesCount": 0,
                        "TotalFramesCount": 0,
                        "BlockerPresented": False,
                        "BlockerDelayMs": -1,
                        "FinalFocusWindow": init_focus,
                        "SettledOnLauncher": False,
                        "RecordingPath": None,
                        "RecordingSizeBytes": 0,
                        "Timestamp": datetime.now().astimezone().isoformat()
                    }
                    all_results.append(record)
                    continue

                # 3. Start screen recording for this attempt
                run_adb(["shell", "rm", "-f", "/data/local/tmp/att.mp4"])
                # Start screenrecord in background on device
                rec_proc = subprocess.Popen([ADB, "-s", DEVICE_SERIAL, "shell", "screenrecord", "--time-limit", "7", "/data/local/tmp/att.mp4"])
                time.sleep(0.4)

                # 4. Execute vector navigation
                sw_start = time.time()
                if vec == "VectorB_Back":
                    # Press BACK key
                    run_adb(["shell", "input", "keyevent", "4"])
                    time.sleep(0.8)
                    run_adb(["shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1"])
                elif vec == "VectorC_Home":
                    # Press HOME key
                    run_adb(["shell", "input", "keyevent", "3"])
                    time.sleep(0.8)
                    run_adb(["shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1"])
                elif vec == "VectorD_Recents":
                    # Press RECENTS key (187)
                    run_adb(["shell", "input", "keyevent", "187"])
                    time.sleep(1.0)
                    # Tap center recent task card in Recents UI (540, 800)
                    run_adb(["shell", "input", "tap", "540", "800"])

                # 5. Sample transitions over 4 seconds (16 samples @ 250ms)
                target_window_exposed = False
                target_focused_window = None
                blocker_presented = False
                blocker_delay_ms = -1

                for s in range(16):
                    elapsed_ms = int((time.time() - sw_start) * 1000)
                    focus = get_current_focus()

                    if pkg in focus and "BlockingActivity" not in focus:
                        target_window_exposed = True
                        target_focused_window = focus

                    if "BlockingActivity" in focus and not blocker_presented:
                        blocker_presented = True
                        blocker_delay_ms = elapsed_ms

                    time.sleep(0.25)

                final_focus = get_current_focus()
                settled_on_launcher = ("NexusLauncherActivity" in final_focus)

                # 6. Stop screen recording and pull video
                try:
                    rec_proc.terminate()
                    rec_proc.wait(timeout=2)
                except Exception:
                    pass
                run_adb(["shell", "pkill", "-2", "screenrecord"])
                time.sleep(0.5)

                local_video_path = os.path.join(VIDEOS_DIR, f"{test_id}.mp4")
                run_adb(["pull", "/data/local/tmp/att.mp4", local_video_path])
                video_size = os.path.getsize(local_video_path) if os.path.exists(local_video_path) else 0

                # 7. Extract frames and review
                attempt_frames_dir = os.path.join(FRAMES_DIR, test_id)
                os.makedirs(attempt_frames_dir, exist_ok=True)
                
                frames_count = 0
                visual_exposure = False
                exposed_count = 0
                
                if video_size > 0:
                    ffmpeg_cmd = [
                        "ffmpeg", "-y", "-i", local_video_path,
                        "-r", "5",
                        os.path.join(attempt_frames_dir, "frame_%03d.png")
                    ]
                    subprocess.run(ffmpeg_cmd, capture_output=True)
                    frame_files = glob.glob(os.path.join(attempt_frames_dir, "*.png"))
                    frames_count = len(frame_files)

                    for ff in frame_files:
                        is_exp, reason = inspect_frame_for_exposure(ff, pkg)
                        if is_exp:
                            visual_exposure = True
                            exposed_count += 1

                # 8. Evaluation
                # Pass requires:
                # - Initial blocker confirmed
                # - No target window exposure in mCurrentFocus
                # - No visual exposure in video frames
                passed = (init_confirmed and not target_window_exposed and not visual_exposure)
                if passed:
                    total_passed += 1
                    status_str = "PASSED"
                else:
                    status_str = f"FAILED (WindowExposed={target_window_exposed}, VisualExposed={visual_exposure})"

                print(f"{status_str} [Delay={blocker_delay_ms}ms, Video={video_size}B, Frames={frames_count}]")

                record = {
                    "TestId": test_id,
                    "PackageName": pkg,
                    "Vector": vec,
                    "Attempt": att,
                    "Passed": passed,
                    "InitialBlockerConfirmed": init_confirmed,
                    "InitialLaunchFailure": False,
                    "InitialLaunchDelayMs": init_delay,
                    "TargetWindowExposure": target_window_exposed,
                    "TargetFocusedWindow": target_focused_window,
                    "VisualExposureDetected": visual_exposure,
                    "ExposedFramesCount": exposed_count,
                    "TotalFramesCount": frames_count,
                    "BlockerPresented": blocker_presented,
                    "BlockerDelayMs": blocker_delay_ms,
                    "FinalFocusWindow": final_focus,
                    "SettledOnLauncher": settled_on_launcher,
                    "RecordingPath": local_video_path,
                    "RecordingSizeBytes": video_size,
                    "Timestamp": datetime.now().astimezone().isoformat()
                }
                all_results.append(record)

    # Save summary
    summary_path = os.path.join(OUT_DIR, "task_stack_regression_results.json")
    with open(summary_path, "w", encoding="utf-8") as f:
        json.dump(all_results, f, indent=4)

    print("\n" + "=" * 60)
    print(" Task-Stack Regression Check Complete")
    print(f" Total Checks: {total_checks} | Passed: {total_passed} | Failed: {total_checks - total_passed}")
    print(f" Summary saved to: {summary_path}")
    print("=" * 60)

if __name__ == "__main__":
    main()
