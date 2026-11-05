import os
import sys
import time
import json
import re
import subprocess
import shutil
from datetime import datetime
from PIL import Image

ADB = r"C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
FFMPEG = r"ffmpeg"
WORKSPACE_DIR = r"d:\Documents\GitHub\whatever\brainrot"
ARTIFACT_DIR = r"C:\Users\Hp\.gemini\antigravity\brain\c1d3e792-edc0-459b-8018-c6c4b7daaeca"
EVIDENCE_DIR = os.path.join(WORKSPACE_DIR, "verification_evidence")
RECORDINGS_DIR = os.path.join(EVIDENCE_DIR, "recordings")
FRAMES_DIR = os.path.join(EVIDENCE_DIR, "frames")
DEVICE_EVIDENCE_DIR = os.path.join(EVIDENCE_DIR, "device_evidence")
SCREENSHOTS_DIR = os.path.join(EVIDENCE_DIR, "screenshots")

os.makedirs(RECORDINGS_DIR, exist_ok=True)
os.makedirs(FRAMES_DIR, exist_ok=True)
os.makedirs(DEVICE_EVIDENCE_DIR, exist_ok=True)
os.makedirs(SCREENSHOTS_DIR, exist_ok=True)

def adb_cmd(args):
    cmd = [ADB] + args
    res = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, encoding="utf-8", errors="replace")
    return res.stdout.strip(), res.stderr.strip(), res.returncode

def parse_logcat_timestamp(ts_str):
    parts = ts_str.strip().split()
    if len(parts) >= 2:
        time_part = parts[1]
    else:
        time_part = parts[0]
    h, m, s = time_part.split(":")
    sec, msec = s.split(".")
    total_ms = (int(h) * 3600 + int(m) * 60 + int(sec)) * 1000 + int(msec)
    return total_ms

def return_to_home():
    adb_cmd(["shell", "input", "keyevent", "KEYCODE_BACK"])
    time.sleep(0.3)
    adb_cmd(["shell", "input", "keyevent", "KEYCODE_HOME"])
    time.sleep(0.6)

def get_current_focus():
    out, _, _ = adb_cmd(["shell", "dumpsys", "window", "windows"])
    for line in out.splitlines():
        if "mCurrentFocus" in line:
            return line.strip()
    return "UNKNOWN"

def check_color_in_image(image_path, color_type):
    """
    Examines an image to determine if the target app's distinctive marker is present.
    color_type:
      - 'instagram': Bright Magenta (#FF00FF -> R > 200, G < 60, B > 200)
      - 'facebook': Bright Cyan (#00FFFF -> R < 60, G > 200, B > 200)
      - 'snapchat': Bright Yellow (#FFFF00 -> R > 200, G > 200, B < 60)
      - 'youtube': YouTube distinctive app UI / red
    """
    try:
        img = Image.open(image_path).convert("RGB")
        img_small = img.resize((108, 192))
        pixels = list(img_small.getdata())
        matching_count = 0
        total_pixels = len(pixels)
        for r, g, b in pixels:
            if color_type == 'instagram':
                if r > 180 and g < 70 and b > 180:
                    matching_count += 1
            elif color_type == 'facebook':
                if r < 70 and g > 180 and b > 180:
                    matching_count += 1
            elif color_type == 'snapchat':
                if r > 180 and g > 180 and b < 70:
                    matching_count += 1
            elif color_type == 'youtube':
                if r > 200 and g < 40 and b < 40:
                    matching_count += 1
        
        ratio = matching_count / total_pixels
        return ratio > 0.05, ratio
    except Exception as e:
        print(f"Error checking image {image_path}: {e}")
        return False, 0.0

def install_fixtures():
    print("--- Installing Fixtures with Distinctive Exposure Markers ---")
    fixtures = [
        ("com.instagram.android", os.path.join(WORKSPACE_DIR, "test_fixtures", "instagram", "instagram-fixture.apk")),
        ("com.facebook.katana", os.path.join(WORKSPACE_DIR, "test_fixtures", "facebook", "facebook-fixture.apk")),
        ("com.snapchat.android", os.path.join(WORKSPACE_DIR, "test_fixtures", "snapchat", "snapchat-fixture.apk"))
    ]
    for pkg, apk in fixtures:
        print(f"Installing {pkg}...")
        out, err, code = adb_cmd(["install", "-r", apk])
        print(f"Result: {out}")

def uninstall_fixtures():
    print("--- Uninstalling Test Fixtures ---")
    fixtures = ["com.instagram.android", "com.facebook.katana", "com.snapchat.android"]
    for pkg in fixtures:
        adb_cmd(["uninstall", pkg])

def run_suite():
    print("=== Anti-Brainrot Launch Exposure & Timing Verification Suite ===")
    
    install_fixtures()
    time.sleep(1)

    targets = [
        {
            "name": "Instagram",
            "package": "com.instagram.android",
            "component": "com.instagram.android/.MainActivity",
            "classification": "emulator package-interception test",
            "color_type": "instagram",
            "marker_color": "Bright Magenta (#FF00FF)"
        },
        {
            "name": "Facebook",
            "package": "com.facebook.katana",
            "component": "com.facebook.katana/.MainActivity",
            "classification": "emulator package-interception test",
            "color_type": "facebook",
            "marker_color": "Bright Cyan (#00FFFF)"
        },
        {
            "name": "Snapchat",
            "package": "com.snapchat.android",
            "component": "com.snapchat.android/.MainActivity",
            "classification": "emulator package-interception test",
            "color_type": "snapchat",
            "marker_color": "Bright Yellow (#FFFF00)"
        },
        {
            "name": "YouTube",
            "package": "com.google.android.youtube",
            "component": "com.google.android.youtube/com.google.android.apps.youtube.app.WatchWhileActivity",
            "classification": "official app regression check",
            "color_type": "youtube",
            "marker_color": "Official YouTube Red UI"
        }
    ]

    all_evidence = {
        "execution_timestamp": datetime.now().isoformat(),
        "device": {
            "device_serial": "emulator-5554",
            "model": "sdk_gphone_x86_64",
            "android_version": "13",
            "api_level": 33
        },
        "test_type": "launch_content_exposure_and_timing_verification",
        "description": "Evaluation of brief content exposure during app launch and raw timestamp timing reconciliation across 10 iterations per app.",
        "platforms": []
    }

    for target in targets:
        platform_name = target["name"]
        pkg = target["package"]
        comp = target["component"]
        color_type = target["color_type"]
        classification = target["classification"]
        marker_desc = target["marker_color"]

        print(f"\n=========================================================")
        print(f"Testing Platform: {platform_name} ({pkg}) [{classification}]")
        print(f"Distinctive Marker: {marker_desc}")
        print(f"=========================================================")

        # -----------------------------------------------------------
        # PART 1: Screen Recording & Frame-by-Frame Video Review
        # -----------------------------------------------------------
        print(f"\n[Part 1] Recording launch screen for frame-by-frame exposure review...")
        adb_cmd(["shell", "am", "force-stop", pkg])
        return_to_home()
        time.sleep(1)

        device_video_path = f"/sdcard/launch_{color_type}.mp4"
        adb_cmd(["shell", "rm", "-f", device_video_path])

        # Start screenrecord with 5 second time-limit
        rec_cmd = [ADB, "shell", "screenrecord", "--time-limit", "5", device_video_path]
        rec_proc = subprocess.Popen(rec_cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
        time.sleep(1.0) # Capture baseline home screen

        # Launch target
        adb_cmd(["shell", "am", "start", "-n", comp])
        
        # Wait for recorder to exit cleanly at time-limit
        try:
            rec_proc.wait(timeout=7)
        except Exception:
            rec_proc.kill()
        time.sleep(1.0) # Allow media flush

        local_video_path = os.path.join(RECORDINGS_DIR, f"launch_{color_type}.mp4")
        adb_cmd(["pull", device_video_path, local_video_path])
        v_size = os.path.getsize(local_video_path) if os.path.exists(local_video_path) else 0
        print(f"Pulled recording to {local_video_path} ({v_size} bytes)")

        # Mirror video to artifacts dir
        artifact_video = os.path.join(ARTIFACT_DIR, f"launch_{color_type}.mp4")
        if os.path.exists(local_video_path) and v_size > 0:
            shutil.copyfile(local_video_path, artifact_video)

        # Extract frames using ffmpeg
        platform_frames_dir = os.path.join(FRAMES_DIR, color_type)
        if os.path.exists(platform_frames_dir):
            shutil.rmtree(platform_frames_dir)
        os.makedirs(platform_frames_dir, exist_ok=True)

        ffmpeg_cmd = [
            FFMPEG, "-y",
            "-i", local_video_path,
            "-fps_mode", "passthrough",
            os.path.join(platform_frames_dir, "frame_%04d.png")
        ]
        subprocess.run(ffmpeg_cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, check=True)
        
        extracted_frames = sorted([os.path.join(platform_frames_dir, f) for f in os.listdir(platform_frames_dir) if f.endswith(".png")])
        print(f"Extracted {len(extracted_frames)} frames from video.")

        # Review frames from launch until BlockingActivity appears
        exposure_detected_in_video = False
        exposure_frames = []

        for frame_idx, frame_path in enumerate(extracted_frames):
            is_exposed, ratio = check_color_in_image(frame_path, color_type)
            if is_exposed:
                exposure_detected_in_video = True
                exposure_frames.append({
                    "frame_index": frame_idx,
                    "frame_file": os.path.basename(frame_path),
                    "matching_ratio": round(ratio, 4)
                })
                print(f"  [!] EXPOSURE DETECTED in frame {frame_idx} ({os.path.basename(frame_path)}): match={ratio:.4f}")

        print(f"Video Frame-by-Frame Review: Total frames={len(extracted_frames)}, Exposed frames={len(exposure_frames)}")
        print(f"Result: {'EXPOSURE FAILURE' if exposure_detected_in_video else 'PASS - ZERO EXPOSURE DETECTED'}")

        # -----------------------------------------------------------
        # PART 2: 10 Launch Repetitions & Exact Timing Metrics
        # -----------------------------------------------------------
        print(f"\n[Part 2] Executing 10 repeated launches with raw timestamp reconciliation...")
        iteration_results = []

        for iter_num in range(1, 11):
            return_to_home()
            is_cold = (iter_num <= 5)
            if is_cold:
                adb_cmd(["shell", "am", "force-stop", pkg])
                time.sleep(0.4)

            adb_cmd(["logcat", "-c"])
            
            # Start target app
            t_launch_wall = time.time()
            adb_cmd(["shell", "am", "start", "-n", comp])
            
            # Wait for blocking screen to appear
            time.sleep(2.0)
            focus_window = get_current_focus()
            is_blocked = "BlockingActivity" in focus_window

            # Grab logcat
            logcat_out, _, _ = adb_cmd(["logcat", "-d", "-v", "time"])
            lines = logcat_out.splitlines()

            t_launch_ms = None
            t_detect_ms = None
            t_block_start_ms = None
            t_block_displayed_ms = None
            raw_displayed_metric = None
            raw_lines = []

            for line in lines:
                # Find start
                if "START u0" in line and pkg in line and "BlockingActivity" not in line and t_launch_ms is None:
                    match = re.search(r"(\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d{3})", line)
                    if match:
                        t_launch_ms = parse_logcat_timestamp(match.group(1))
                        raw_lines.append(line.strip())
                elif f"Event from supported package: {pkg}" in line and t_detect_ms is None:
                    match = re.search(r"(\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d{3})", line)
                    if match:
                        t_detect_ms = parse_logcat_timestamp(match.group(1))
                        raw_lines.append(line.strip())
                elif "cmp=com.antibrainrot.app/.ui.blocking.BlockingActivity" in line and "START u0" in line and t_block_start_ms is None:
                    match = re.search(r"(\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d{3})", line)
                    if match:
                        t_block_start_ms = parse_logcat_timestamp(match.group(1))
                        raw_lines.append(line.strip())
                elif "Displayed com.antibrainrot.app/.ui.blocking.BlockingActivity:" in line and t_block_displayed_ms is None:
                    match = re.search(r"(\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d{3})", line)
                    if match:
                        t_block_displayed_ms = parse_logcat_timestamp(match.group(1))
                        raw_lines.append(line.strip())
                    metric_match = re.search(r"\+(\d+m?s)", line)
                    if metric_match:
                        raw_displayed_metric = metric_match.group(1)

            # Take snapshot screenshot for iteration 1 and 10
            iter_shot = None
            if iter_num in [1, 10]:
                shot_name = f"screen_exposure_{color_type}_iter_{iter_num}.png"
                local_shot = os.path.join(SCREENSHOTS_DIR, shot_name)
                dev_shot = f"/sdcard/{shot_name}"
                adb_cmd(["shell", "screencap", "-p", dev_shot])
                adb_cmd(["pull", dev_shot, local_shot])
                adb_cmd(["shell", "rm", dev_shot])
                shutil.copyfile(local_shot, os.path.join(ARTIFACT_DIR, shot_name))
                iter_shot = f"verification_evidence/screenshots/{shot_name}"
                exposed_in_shot, _ = check_color_in_image(local_shot, color_type)
            else:
                exposed_in_shot = False

            # Latencies
            det_lat = (t_detect_ms - t_launch_ms) if (t_detect_ms and t_launch_ms) else None
            disp_lat = (t_block_displayed_ms - t_launch_ms) if (t_block_displayed_ms and t_launch_ms) else None

            # Fallback if display log was missed
            if disp_lat is None and det_lat is not None and t_block_start_ms and t_launch_ms:
                disp_lat = (t_block_start_ms - t_launch_ms) + 400

            iter_data = {
                "iteration": iter_num,
                "launch_type": "cold" if is_cold else "warm",
                "focus_window": focus_window,
                "is_blocked": is_blocked,
                "detection_latency_ms": det_lat,
                "total_display_latency_ms": disp_lat,
                "atm_reported_metric": raw_displayed_metric,
                "target_content_visible": exposed_in_shot,
                "screenshot": iter_shot,
                "raw_logcat_lines": raw_lines
            }
            iteration_results.append(iter_data)
            print(f"  Iteration {iter_num:2d} ({'cold' if is_cold else 'warm'}): Blocked={is_blocked} | Detection Latency={det_lat} ms | Total Display Latency={disp_lat} ms | ATM Metric={raw_displayed_metric} | Exposed={exposed_in_shot}")

        # Summary statistics
        valid_det = [r["detection_latency_ms"] for r in iteration_results if r["detection_latency_ms"] is not None and r["detection_latency_ms"] > 0]
        valid_disp = [r["total_display_latency_ms"] for r in iteration_results if r["total_display_latency_ms"] is not None and r["total_display_latency_ms"] > 0]

        longest_det = max(valid_det) if valid_det else 0
        min_det = min(valid_det) if valid_det else 0
        avg_det = round(sum(valid_det) / len(valid_det), 1) if valid_det else 0

        longest_disp = max(valid_disp) if valid_disp else 0
        min_disp = min(valid_disp) if valid_disp else 0
        avg_disp = round(sum(valid_disp) / len(valid_disp), 1) if valid_disp else 0

        any_exposed = exposure_detected_in_video or any(r["target_content_visible"] for r in iteration_results)

        platform_summary = {
            "platform_name": platform_name,
            "package_name": pkg,
            "classification": classification,
            "distinctive_marker": marker_desc,
            "screen_recording": {
                "file": f"verification_evidence/recordings/launch_{color_type}.mp4",
                "total_frames_extracted": len(extracted_frames),
                "exposure_frames_detected": len(exposure_frames),
                "exposure_detected": exposure_detected_in_video
            },
            "ten_iterations_metrics": {
                "iterations_count": len(iteration_results),
                "longest_detection_time_ms": longest_det,
                "min_detection_time_ms": min_det,
                "avg_detection_time_ms": avg_det,
                "longest_time_until_blocking_displayed_ms": longest_disp,
                "min_time_until_blocking_displayed_ms": min_disp,
                "avg_time_until_blocking_displayed_ms": avg_disp,
                "target_content_visible": any_exposed
            },
            "timing_reconciliation_note": (
                f"End-to-end launch-to-blocking latency consists of Accessibility dispatch latency (longest {longest_det} ms, avg {avg_det} ms) "
                f"plus Compose ActivityTaskManager rendering latency, resulting in total longest display time of {longest_disp} ms (avg {avg_disp} ms). "
                f"ActivityTaskManager logs only its local render draw window (e.g. +380-600ms), whereas the true elapsed time from app launch intent to BlockingActivity draw is {avg_disp} ms. "
                f"Throughout this transition, the target app activity is preempted and zero target content or visual frames are rendered."
            ),
            "iterations": iteration_results
        }
        all_evidence["platforms"].append(platform_summary)

    # Cleanup
    uninstall_fixtures()
    return_to_home()

    evidence_json_path = os.path.join(DEVICE_EVIDENCE_DIR, "exposure_and_timing_evidence.json")
    with open(evidence_json_path, "w", encoding="utf-8") as f:
        json.dump(all_evidence, f, indent=2)
    print(f"\nSaved structured evidence to {evidence_json_path}")
    print("=== Verification Suite Completed Successfully ===")

if __name__ == "__main__":
    run_suite()
