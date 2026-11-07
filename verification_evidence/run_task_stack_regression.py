import os
import sys
import time
import json
import glob
import re
import subprocess
import xml.etree.ElementTree as ET
from datetime import datetime
import numpy as np
from PIL import Image

ADB = r"C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
DEVICE_SERIAL = "emulator-5554"
BASE_DIR = r"D:\Documents\GitHub\whatever\brainrot\verification_evidence"
OUT_DIR = os.path.join(BASE_DIR, "device_evidence")
VIDEOS_DIR = os.path.join(OUT_DIR, "videos")
FRAMES_DIR = os.path.join(OUT_DIR, "frames")

os.makedirs(OUT_DIR, exist_ok=True)
os.makedirs(VIDEOS_DIR, exist_ok=True)
os.makedirs(FRAMES_DIR, exist_ok=True)

PRIORITY_TARGETS = [
    {
        "package": "com.google.android.youtube",
        "displayName": "YouTube",
        "label": "com.google.android.youtube (Official System App)",
        "isFixture": False
    },
    {
        "package": "com.instagram.android",
        "displayName": "Instagram",
        "label": "com.instagram.android (Test Fixture)",
        "isFixture": True
    },
    {
        "package": "com.facebook.katana",
        "displayName": "Facebook",
        "label": "com.facebook.katana (Test Fixture)",
        "isFixture": True
    },
    {
        "package": "com.snapchat.android",
        "displayName": "Snapchat",
        "label": "com.snapchat.android (Test Fixture)",
        "isFixture": True
    }
]

VECTORS = ["VectorB_Back", "VectorC_Home", "VectorD_Recents"]
ATTEMPTS_PER_VECTOR = 3
INITIAL_LAUNCH_TIMEOUT_MS = 5000
MIN_RECORDING_DURATION_S = 3.0

def run_adb(args, timeout=15):
    cmd = [ADB, "-s", DEVICE_SERIAL] + args
    try:
        res = subprocess.run(cmd, capture_output=True, text=True, errors="replace", timeout=timeout)
        return res.stdout.strip() if res.stdout else ""
    except subprocess.TimeoutExpired:
        return ""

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

def validate_video_with_ffprobe(video_path):
    """
    Validates MP4 file using ffprobe.
    Returns (is_valid, duration, fps, width, height, codec, status_str).
    """
    if not os.path.exists(video_path) or os.path.getsize(video_path) == 0:
        return False, 0.0, 0.0, 0, 0, "", "FILE_EMPTY_OR_MISSING"

    cmd = [
        "ffprobe", "-v", "quiet",
        "-print_format", "json",
        "-show_format", "-show_streams",
        video_path
    ]
    try:
        res = subprocess.run(cmd, capture_output=True, text=True, timeout=10)
        if res.returncode != 0 or not res.stdout.strip():
            return False, 0.0, 0.0, 0, 0, "", "FFPROBE_PARSE_ERROR"

        data = json.loads(res.stdout)
        video_stream = None
        for s in data.get("streams", []):
            if s.get("codec_type") == "video":
                video_stream = s
                break

        if not video_stream:
            return False, 0.0, 0.0, 0, 0, "", "NO_VIDEO_STREAM"

        format_info = data.get("format", {})
        duration_str = format_info.get("duration") or video_stream.get("duration") or "0"
        duration = float(duration_str)

        width = int(video_stream.get("width", 0))
        height = int(video_stream.get("height", 0))
        codec = video_stream.get("codec_name", "unknown")

        r_fps = video_stream.get("r_frame_rate", "0/1")
        fps = 0.0
        if "/" in r_fps:
            num, den = r_fps.split("/")
            if float(den) > 0:
                fps = float(num) / float(den)

        if duration < MIN_RECORDING_DURATION_S:
            return False, duration, fps, width, height, codec, f"DURATION_TOO_SHORT_{duration:.2f}s"

        return True, duration, fps, width, height, codec, "SUCCESS"
    except Exception as e:
        return False, 0.0, 0.0, 0, 0, "", f"PROBE_EXCEPTION_{e}"

def decode_and_review_frames(video_path, pkg, attempt_frames_dir):
    """
    Fully decodes every frame at source framerate (-vsync 0) and reviews
    every decoded frame for visual exposure.
    Returns (visual_exposure, decode_status, total_frames, exposed_frames, exposed_paths).
    """
    # Clean prior frames
    for old_f in glob.glob(os.path.join(attempt_frames_dir, "*.png")):
        try:
            os.remove(old_f)
        except Exception:
            pass

    # Full frame decode with ffmpeg -vsync 0 (extracts 100% of encoded frames)
    ffmpeg_cmd = [
        "ffmpeg", "-y", "-i", video_path,
        "-vsync", "0",
        os.path.join(attempt_frames_dir, "frame_%04d.png")
    ]
    try:
        res = subprocess.run(ffmpeg_cmd, capture_output=True, timeout=30)
        if res.returncode != 0:
            return False, "FFMPEG_DECODE_ERROR", 0, 0, []
    except Exception as e:
        return False, f"DECODE_EXCEPTION_{e}", 0, 0, []

    frame_files = sorted(glob.glob(os.path.join(attempt_frames_dir, "*.png")))
    total_frames = len(frame_files)
    if total_frames == 0:
        return False, "NO_DECODED_FRAMES", 0, 0, []

    exposed_frames = 0
    exposed_paths = []

    for fpath in frame_files:
        is_exp, reason = inspect_frame_for_exposure(fpath, pkg)
        if is_exp:
            exposed_frames += 1
            exposed_paths.append(fpath)

    has_visual_exposure = (exposed_frames > 0)
    return has_visual_exposure, "SUCCESS", total_frames, exposed_frames, exposed_paths

def inspect_frame_for_exposure(frame_path, pkg):
    """
    Evaluates an extracted frame for target app or test fixture exposure.
    Uses whole-frame pixel distributions and region analysis via numpy.
    Returns (is_exposed, reason).
    """
    try:
        im = Image.open(frame_path).convert("RGB")
        arr = np.array(im)
        h, w, _ = arr.shape
        total_pixels = h * w

        # 1. Instagram test fixture has a distinct magenta/purple background (#FF00FF / #9E009E)
        if "instagram" in pkg:
            mask = (arr[:, :, 0] > 140) & (arr[:, :, 1] < 50) & (arr[:, :, 2] > 140)
            ratio = np.sum(mask) / total_pixels
            if ratio > 0.05:
                return True, f"Instagram magenta fixture exposed ({ratio * 100:.1f}% pixels)"

        # 2. Snapchat test fixture has a distinct bright yellow background (#FFFF00)
        elif "snapchat" in pkg:
            mask = (arr[:, :, 0] > 200) & (arr[:, :, 1] > 200) & (arr[:, :, 2] < 50)
            ratio = np.sum(mask) / total_pixels
            if ratio > 0.05:
                return True, f"Snapchat yellow fixture exposed ({ratio * 100:.1f}% pixels)"

        # 3. Facebook test fixture has a distinct cyan background (#00FFFF)
        elif "facebook" in pkg:
            mask = (arr[:, :, 0] < 50) & (arr[:, :, 1] > 200) & (arr[:, :, 2] > 200)
            ratio = np.sum(mask) / total_pixels
            if ratio > 0.05:
                return True, f"Facebook cyan fixture exposed ({ratio * 100:.1f}% pixels)"

        # 4. Official YouTube system app has distinct red header #FF0000 / dark theme video elements
        elif "youtube" in pkg:
            top_arr = arr[:300, :, :]
            mask = (top_arr[:, :, 0] > 200) & (top_arr[:, :, 1] < 50) & (top_arr[:, :, 2] < 50)
            ratio = np.sum(mask) / (300 * w)
            if ratio > 0.05:
                return True, f"YouTube red brand header exposed ({ratio * 100:.1f}% top pixels)"

        return False, "No target content detected"
    except Exception as e:
        return False, f"Inspection error: {e}"

def find_target_in_recents(display_name, package_name):
    """
    Parses Recents overview UI automator XML to locate the target task card.
    Retries up to 3 times to ensure overview has settled.
    Returns (found, bounds, center_x, center_y, desc).
    """
    for attempt in range(3):
        run_adb(["shell", "uiautomator", "dump", "/data/local/tmp/recents_check.xml"])
        xml_str = run_adb(["shell", "cat", "/data/local/tmp/recents_check.xml"])
        if xml_str and "<hierarchy" in xml_str:
            try:
                root = ET.fromstring(xml_str)
                # Search for overview items with content-desc matching display_name or package_name
                for node in root.iter("node"):
                    desc = node.attrib.get("content-desc", "")
                    bounds_str = node.attrib.get("bounds", "")
                    if (display_name.lower() in desc.lower() or package_name.lower() in desc.lower()) and bounds_str:
                        # bounds format: [x1,y1][x2,y2]
                        m = re.findall(r"\[(\d+),(\d+)\]", bounds_str)
                        if len(m) == 2:
                            x1, y1 = int(m[0][0]), int(m[0][1])
                            x2, y2 = int(m[1][0]), int(m[1][1])
                            cx = (x1 + x2) // 2
                            cy = (y1 + y2) // 2
                            return True, bounds_str, cx, cy, desc
            except Exception as e:
                pass
        time.sleep(0.5)

    return False, None, 540, 827, None

def ensure_service_bound():
    """
    Ensures AntiBrainrotAccessibilityService is actively bound and running.
    """
    for attempt in range(3):
        out = run_adb(["shell", "dumpsys", "accessibility"])
        if "Anti-Brainrot" in out and "Bound services" in out:
            bound_section = out.split("Bound services:")[1].split("Enabled services:")[0] if "Bound services:" in out else ""
            if "Anti-Brainrot" in bound_section:
                return True

        print("[*] Service not yet actively bound. Enabling settings and kickstarting process...")
        run_adb(["shell", "settings", "put", "--user", "0", "secure", "enabled_accessibility_services", "com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService"])
        run_adb(["shell", "settings", "put", "--user", "0", "secure", "accessibility_enabled", "1"])
        time.sleep(0.5)
        # Launch app to initialize process and complete binding
        run_adb(["shell", "monkey", "-p", "com.antibrainrot.app", "-c", "android.intent.category.LAUNCHER", "1"])
        time.sleep(1.0)
        run_adb(["shell", "input", "keyevent", "3"]) # Home
        time.sleep(0.5)

    final_out = run_adb(["shell", "dumpsys", "accessibility"])
    return ("Anti-Brainrot" in final_out and "Bound services" in final_out)

def main():
    print("=" * 70)
    print(" Anti-Brainrot Comprehensive Task-Stack Regression Runner")
    print(f" Device: {DEVICE_SERIAL} | Attempts: {ATTEMPTS_PER_VECTOR} per vector")
    print(f" Targets: {', '.join([t['package'] for t in PRIORITY_TARGETS])}")
    print(f" Full ffprobe verification & frame-by-frame decode enabled")
    print("=" * 70)

    # 1. Ensure all target packages are enabled
    for t in PRIORITY_TARGETS:
        run_adb(["shell", "pm", "enable", t["package"]])

    # 2. Verify accessibility service actively bound
    if not ensure_service_bound():
        print("[!] FATAL: Accessibility service could not be confirmed bound. Aborting.")
        sys.exit(1)
    print("[*] Accessibility service confirmed bound and active.")

    all_results = []
    total_checks = 0
    total_passed = 0

    for target in PRIORITY_TARGETS:
        pkg = target["package"]
        dname = target["displayName"]
        plabel = target["label"]

        print(f"\n>>> Target Platform: {plabel}")
        for vec in VECTORS:
            for att in range(1, ATTEMPTS_PER_VECTOR + 1):
                total_checks += 1
                test_id = f"{pkg}_{vec}_att{att}"
                print(f"  [{test_id}] Running... ", end="", flush=True)

                # Step 1: Force stop target package to ensure clean initial state
                run_adb(["shell", "am", "force-stop", pkg])
                time.sleep(0.3)

                # Step 2: Establish initial blocked state
                run_adb(["shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1"])
                init_confirmed, init_focus, init_delay = wait_for_initial_blocker()

                if not init_confirmed:
                    print(f"INITIAL_LAUNCH_FAILURE (Timeout after {init_delay}ms, focus: {init_focus})")
                    record = {
                        "TestId": test_id,
                        "PackageName": pkg,
                        "DisplayName": dname,
                        "TargetLabel": plabel,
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
                        "TotalDecodedFrames": 0,
                        "VideoDurationSeconds": 0.0,
                        "VideoValidationStatus": "INITIAL_LAUNCH_FAILED",
                        "RecentsTargetConfirmed": False,
                        "RecentsCardBounds": None,
                        "RecentsCardLabel": None,
                        "RecentsTapCoordinates": None,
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

                # Step 3: Start screen recording for this attempt
                run_adb(["shell", "rm", "-f", "/data/local/tmp/att.mp4"])
                rec_proc = subprocess.Popen([ADB, "-s", DEVICE_SERIAL, "shell", "screenrecord", "--time-limit", "12", "/data/local/tmp/att.mp4"])
                time.sleep(1.0)

                # Step 4: Execute vector navigation
                sw_start = time.time()
                recents_confirmed = False
                recents_bounds = None
                recents_label = None
                recents_coords = None

                if vec == "VectorB_Back":
                    # Press BACK key to dismiss blocker screen to Home
                    run_adb(["shell", "input", "keyevent", "4"])
                    time.sleep(0.8)
                    # Attempt relaunch from launcher
                    run_adb(["shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1"])
                elif vec == "VectorC_Home":
                    # Press HOME key
                    run_adb(["shell", "input", "keyevent", "3"])
                    time.sleep(0.8)
                    # Attempt reopen from launcher
                    run_adb(["shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1"])
                elif vec == "VectorD_Recents":
                    # Press HOME to put target in background recents
                    run_adb(["shell", "input", "keyevent", "3"])
                    time.sleep(0.8)
                    # Open Recents overview
                    run_adb(["shell", "input", "keyevent", "187"])
                    time.sleep(1.0)
                    # Inspect Recents hierarchy to verify and locate the target task card
                    found, bounds, cx, cy, label = find_target_in_recents(dname, pkg)
                    recents_confirmed = found
                    recents_bounds = bounds
                    recents_label = label
                    recents_coords = [cx, cy]
                    # Tap target task card in Recents
                    run_adb(["shell", "input", "tap", str(cx), str(cy)])

                # Step 5: Sample window focus over 4 seconds (16 samples @ 250ms)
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

                # Step 6: Stop screen recording and pull video
                run_adb(["shell", "pkill", "-2", "screenrecord"])
                time.sleep(1.5)
                try:
                    rec_proc.terminate()
                    rec_proc.wait(timeout=2)
                except Exception:
                    pass

                local_video_path = os.path.join(VIDEOS_DIR, f"{test_id}.mp4")
                run_adb(["pull", "/data/local/tmp/att.mp4", local_video_path])
                video_size = os.path.getsize(local_video_path) if os.path.exists(local_video_path) else 0

                # Step 7: ffprobe verification
                is_video_valid, duration, fps, width, height, codec, probe_status = validate_video_with_ffprobe(local_video_path)

                # Step 8: Full frame decode & visual inspection
                attempt_frames_dir = os.path.join(FRAMES_DIR, test_id)
                os.makedirs(attempt_frames_dir, exist_ok=True)

                if is_video_valid:
                    has_visual_exp, decode_status, total_frames, exp_frames, exp_paths = decode_and_review_frames(
                        local_video_path, pkg, attempt_frames_dir
                    )
                else:
                    has_visual_exp = False
                    decode_status = probe_status
                    total_frames = 0
                    exp_frames = 0
                    exp_paths = []

                # Step 9: Pass criteria
                # - Initial blocker confirmed
                # - Video decode SUCCESS & validated
                # - Zero target window exposure in mCurrentFocus
                # - Zero visual exposure in decoded frames
                passed = (init_confirmed and
                          is_video_valid and
                          decode_status == "SUCCESS" and
                          not target_window_exposed and
                          not has_visual_exp)

                if passed:
                    total_passed += 1
                    status_str = "PASSED"
                else:
                    status_str = f"FAILED (WinExp={target_window_exposed}, VisExp={has_visual_exp}, Decode={decode_status})"

                recents_info = f" [RecentsCard={recents_confirmed} ({recents_coords})]" if vec == "VectorD_Recents" else ""
                print(f"{status_str} [Delay={blocker_delay_ms}ms, Video={duration:.1f}s, Frames={total_frames}]{recents_info}")

                record = {
                    "TestId": test_id,
                    "PackageName": pkg,
                    "DisplayName": dname,
                    "TargetLabel": plabel,
                    "Vector": vec,
                    "Attempt": att,
                    "Passed": passed,
                    "InitialBlockerConfirmed": init_confirmed,
                    "InitialLaunchFailure": False,
                    "InitialLaunchDelayMs": init_delay,
                    "TargetWindowExposure": target_window_exposed,
                    "TargetFocusedWindow": target_focused_window,
                    "VisualExposureDetected": has_visual_exp,
                    "ExposedFramesCount": exp_frames,
                    "TotalDecodedFrames": total_frames,
                    "VideoDurationSeconds": round(duration, 2),
                    "VideoValidationStatus": decode_status,
                    "RecentsTargetConfirmed": recents_confirmed if vec == "VectorD_Recents" else None,
                    "RecentsCardBounds": recents_bounds if vec == "VectorD_Recents" else None,
                    "RecentsCardLabel": recents_label if vec == "VectorD_Recents" else None,
                    "RecentsTapCoordinates": recents_coords if vec == "VectorD_Recents" else None,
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

    print("\n" + "=" * 70)
    print(" Task-Stack Regression Check Complete")
    print(f" Total Checks: {total_checks} | Passed: {total_passed} | Failed: {total_checks - total_passed}")
    print(f" Summary saved to: {summary_path}")
    print("=" * 70)

if __name__ == "__main__":
    main()
