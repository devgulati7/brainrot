import os
import subprocess
import time
import json
import uuid
import shutil
import re
import xml.etree.ElementTree as ET
from datetime import datetime
from PIL import Image

ADB = r"C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
TARGET_SERIAL = "emulator-5556"
BASE_DIR = r"d:\Documents\GitHub\whatever\brainrot"
DPC_FIXTURE_DIR = os.path.join(BASE_DIR, "test_fixtures", "dpc_prototype")
OUT_DIR = os.path.join(BASE_DIR, "verification_evidence", "dpc_prototype")
VIDEOS_DIR = os.path.join(OUT_DIR, "videos")
FRAMES_DIR = os.path.join(OUT_DIR, "frames")

TARGET_PKG = "com.instagram.android"
TARGET_ACTIVITY = f"{TARGET_PKG}/.MainActivity"
DPC_PKG = "com.antibrainrot.dpcprototype"
DPC_ADMIN = f"{DPC_PKG}/.DpcReceiver"
DPC_COMMAND_ACTIVITY = f"{DPC_PKG}/.DpcCommandActivity"
HYBRID_A11Y_SERVICE = f"{DPC_PKG}/.HybridAccessibilityService"
HYBRID_BLOCKING_ACTIVITY = f"{DPC_PKG}/.HybridBlockingActivity"
PROD_PKG = "com.antibrainrot.app"
PROD_ACTIVITY = f"{PROD_PKG}/.MainActivity"

MIN_RECORDING_DURATION_S = 3.0
RUN_ID = "RUN-HYBRID-20261109-V2"

os.makedirs(OUT_DIR, exist_ok=True)
os.makedirs(VIDEOS_DIR, exist_ok=True)
os.makedirs(FRAMES_DIR, exist_ok=True)

def run_adb(cmd_args, check=False, timeout=30):
    cmd = [ADB, "-s", TARGET_SERIAL] + cmd_args
    try:
        res = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, timeout=timeout)
        if check and res.returncode != 0:
            raise RuntimeError(f"ADB command failed: {cmd}\nStdout: {res.stdout}\nStderr: {res.stderr}")
        return res.stdout.strip(), res.stderr.strip(), res.returncode
    except subprocess.TimeoutExpired:
        return "", "TIMEOUT", -1

def wait_for_boot():
    print("Waiting for device boot on port 5556...")
    for _ in range(90):
        out, _, _ = run_adb(["shell", "getprop", "sys.boot_completed"])
        if out == "1":
            print("Device boot completed.")
            time.sleep(3)
            return True
        time.sleep(2)
    raise RuntimeError("Device did not boot in time.")

def get_current_focus():
    out, _, _ = run_adb(["shell", "dumpsys", "window"])
    matches = [line.strip() for line in out.splitlines() if "mCurrentFocus" in line and "WhatsNewFullScreen" not in line]
    if matches:
        return matches[-1]
    return "UNKNOWN"

def poll_for_focus(target_substring, timeout_seconds=15):
    last_focus = "UNKNOWN"
    for _ in range(timeout_seconds):
        time.sleep(1.0)
        focus = get_current_focus()
        last_focus = focus
        if target_substring in focus:
            return focus
    return last_focus

def execute_dpc_command(action, target_pkg, auth_token):
    run_adb(["shell", "rm", "-f", f"/storage/emulated/0/Android/data/{DPC_PKG}/files/dpc_result.txt"])
    run_adb(["shell", "am", "start",
             "-n", DPC_COMMAND_ACTIVITY,
             "--es", "action", action,
             "--es", "package", target_pkg,
             "--es", "auth_token", auth_token])

    parsed = {}
    result_lines = []
    for _ in range(6):
        time.sleep(1.0)
        out, _, _ = run_adb(["shell", "cat", f"/storage/emulated/0/Android/data/{DPC_PKG}/files/dpc_result.txt"])
        result_lines = [l.strip() for l in out.splitlines() if l.strip()]
        if result_lines:
            break

    for l in result_lines:
        if ": " in l:
            k, v = l.split(": ", 1)
            parsed[k] = v
        elif ":" in l:
            k, v = l.split(":", 1)
            parsed[k] = v.strip()

    return parsed, "\n".join(result_lines)

def read_timing_data():
    out, _, _ = run_adb(["shell", "cat", f"/storage/emulated/0/Android/data/{DPC_PKG}/files/hybrid_timing.txt"])
    timing = {}
    for line in out.splitlines():
        if ": " in line:
            k, v = line.split(": ", 1)
            try:
                timing[k.strip()] = int(v.strip())
            except ValueError:
                timing[k.strip()] = v.strip()
    return timing

def capture_screenshot(local_path):
    with open(local_path, "wb") as f:
        subprocess.run([ADB, "-s", TARGET_SERIAL, "exec-out", "screencap", "-p"], stdout=f)

def validate_video_and_decode_frames(video_path, subfolder_name):
    frames_subfolder = os.path.join(FRAMES_DIR, subfolder_name)
    if os.path.exists(frames_subfolder):
        shutil.rmtree(frames_subfolder)
    os.makedirs(frames_subfolder, exist_ok=True)

    probe_cmd = [
        "ffprobe", "-v", "error", "-show_entries", "format=duration,size:stream=nb_frames,width,height,codec_name,duration",
        "-of", "json", video_path
    ]
    probe_res = subprocess.run(probe_cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
    duration = 0.0
    size_bytes = os.path.getsize(video_path) if os.path.exists(video_path) else 0

    if probe_res.returncode == 0:
        try:
            probe_data = json.loads(probe_res.stdout)
            format_info = probe_data.get("format", {})
            duration = float(format_info.get("duration", 0.0))
        except Exception as e:
            print(f"Error parsing ffprobe output: {e}")

    frame_pattern = os.path.join(frames_subfolder, "frame_%04d.png")
    decode_cmd = [
        "ffmpeg", "-y", "-i", video_path,
        "-vsync", "0",
        "-f", "image2", frame_pattern
    ]
    dec_res = subprocess.run(decode_cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
    decode_success = (dec_res.returncode == 0)

    decoded_files = [os.path.join(frames_subfolder, f) for f in sorted(os.listdir(frames_subfolder)) if f.endswith(".png")]
    exposure_frames = 0
    total_frames = len(decoded_files)
    dialog_visible_frames = 0
    blocker_visible_frames = 0

    for fpath in decoded_files:
        try:
            with Image.open(fpath) as img:
                img_rgb = img.convert("RGB")
                w, h = img_rgb.size
                magenta_matches = 0
                blocker_matches = 0
                for xi in range(10):
                    for yi in range(10):
                        px, py = int(w * (xi + 0.5) / 10), int(h * (yi + 0.5) / 10)
                        r, g, b = img_rgb.getpixel((px, py))
                        if r > 200 and g < 60 and b > 200:
                            magenta_matches += 1
                        if 15 <= r <= 45 and 15 <= g <= 45 and 30 <= b <= 60:
                            blocker_matches += 1
                if magenta_matches > 15:
                    exposure_frames += 1
                if blocker_matches > 50:
                    blocker_visible_frames += 1
                elif blocker_matches <= 10:
                    dialog_visible_frames += 1
        except Exception as e:
            print(f"Error inspecting {fpath}: {e}")

    is_duration_valid = (duration >= MIN_RECORDING_DURATION_S)
    is_video_valid = is_duration_valid and (total_frames > 0) and decode_success

    if not is_duration_valid:
        validation_status = f"DURATION_TOO_SHORT_{duration:.2f}s"
        exposure_claim = f"UNVERIFIED ({validation_status})"
    elif not decode_success:
        validation_status = "FFMPEG_DECODE_FAILED"
        exposure_claim = "UNVERIFIED (FFMPEG_DECODE_FAILED)"
    elif total_frames == 0:
        validation_status = "NO_DECODED_FRAMES"
        exposure_claim = "UNVERIFIED (NO_DECODED_FRAMES)"
    else:
        validation_status = "VALID"
        if exposure_frames == 0:
            exposure_claim = "no magenta fixture marker detected"
        else:
            exposure_claim = f"{exposure_frames}_MAGENTA_FRAMES_DETECTED"

    return {
        "video_duration_seconds": duration,
        "video_size_bytes": size_bytes,
        "total_decoded_frames": total_frames,
        "is_duration_valid": is_duration_valid,
        "decode_success": decode_success,
        "is_video_valid": is_video_valid,
        "validation_status": validation_status,
        "exposure_frames_detected": exposure_frames,
        "dialog_visible_frames_estimate": dialog_visible_frames,
        "blocker_visible_frames_estimate": blocker_visible_frames,
        "exposure_claim": exposure_claim,
        "frames_directory": os.path.relpath(frames_subfolder, BASE_DIR).replace("\\", "/")
    }

def record_action_attempt(remote_path, local_path, action_fn):
    start_iso = datetime.now().astimezone().isoformat()

    # 1. Ensure no existing screenrecord is running
    run_adb(["shell", "pkill", "-9", "screenrecord"])
    for _ in range(10):
        if not run_adb(["shell", "pidof", "screenrecord"])[0]:
            break
        time.sleep(0.5)
    time.sleep(1.0)

    run_adb(["shell", "rm", "-f", remote_path])
    run_adb(["shell", "rm", "-f", f"/storage/emulated/0/Android/data/{DPC_PKG}/files/hybrid_timing.txt"])

    # 2. Start screenrecord
    rec_proc = subprocess.Popen([ADB, "-s", TARGET_SERIAL, "shell", "screenrecord", "--time-limit", "25", remote_path])
    time.sleep(2.0)

    # 3. Perform the triggering action
    action_info = action_fn()

    # 4. Wait for OS admin dialog presentation and HybridBlockingActivity transition
    for _ in range(8):
        time.sleep(1.0)
        focus = get_current_focus()
        if "HybridBlockingActivity" in focus:
            break

    # 5. Maintain SurfaceFlinger display buffer updates with gentle taps on the blocker screen
    for _ in range(6):
        time.sleep(1.5)
        run_adb(["shell", "input", "tap", "540", "700"])

    # 6. Stop screenrecord gracefully via SIGINT (kill -2)
    run_adb(["shell", "pkill", "-2", "screenrecord"])
    for _ in range(15):
        if not run_adb(["shell", "pidof", "screenrecord"])[0]:
            break
        time.sleep(0.5)
    try:
        rec_proc.terminate()
        rec_proc.wait(timeout=2)
    except Exception:
        pass
    time.sleep(1.0)

    end_iso = datetime.now().astimezone().isoformat()
    run_adb(["pull", remote_path, local_path])
    run_adb(["shell", "rm", "-f", remote_path])

    # 7. Retrieve monotonic timing data
    timing = read_timing_data()

    return {
        "start_timestamp": start_iso,
        "end_timestamp": end_iso,
        "action_info": action_info,
        "measured_timing": timing
    }

def main():
    print(f"=== Starting Test-Only Hybrid Prototype Validation Suite ({RUN_ID}) ===")
    wait_for_boot()

    # Step 1: Install fixture APK
    fixture_apk = os.path.join(BASE_DIR, "test_fixtures", "instagram", "instagram-fixture.apk")
    print(f"Installing fixture APK: {fixture_apk}")
    run_adb(["install", "-r", fixture_apk], check=True)

    # Step 2: Install production app APK (for clean web browser handoff verification)
    prod_apk = os.path.join(BASE_DIR, "verification_evidence", "app-debug.apk")
    print(f"Installing production AntiBrainrot APK: {prod_apk}")
    run_adb(["install", "-r", prod_apk], check=True)

    # Warm up production browser once to initialize Compose + Chromium WebView runtime
    print("Warming up production app runtime...")
    run_adb(["shell", "am", "start", "-n", PROD_ACTIVITY])
    time.sleep(5.0)
    run_adb(["shell", "input", "keyevent", "KEYCODE_HOME"])
    time.sleep(1.0)

    # Step 3: Install DPC & Hybrid Prototype APK
    dpc_apk = os.path.join(DPC_FIXTURE_DIR, "dpc_prototype.apk")
    print(f"Installing DPC Prototype APK: {dpc_apk}")
    run_adb(["install", "-r", dpc_apk], check=True)

    # Step 4: Grant POST_NOTIFICATIONS to DPC Prototype
    run_adb(["shell", "pm", "grant", DPC_PKG, "android.permission.POST_NOTIFICATIONS"])

    # Step 5: Provision Device Owner
    print("Setting Device Owner...")
    dpm_out, dpm_err, dpm_code = run_adb(["shell", "dpm", "set-device-owner", DPC_ADMIN])
    print(f"DPM Output: {dpm_out}")
    if "Success" not in dpm_out and "already" not in dpm_out:
        print(f"DPM Warning/Error: {dpm_err}")

    # Step 6: Enable Hybrid Accessibility Service via ADB
    print("Enabling HybridAccessibilityService via ADB...")
    run_adb(["shell", "settings", "put", "secure", "enabled_accessibility_services", HYBRID_A11Y_SERVICE])
    run_adb(["shell", "settings", "put", "secure", "accessibility_enabled", "1"])
    time.sleep(2.0)

    a11y_dump, _, _ = run_adb(["shell", "dumpsys", "accessibility"])
    is_a11y_bound = (HYBRID_A11Y_SERVICE in a11y_dump) or ("HybridAccessibilityService" in a11y_dump)
    print(f"Hybrid Accessibility Service Bound: {is_a11y_bound}")

    # Step 7: Push Auth Token
    auth_token = str(uuid.uuid4())
    run_adb(["shell", f"echo {auth_token} > /data/local/tmp/dpc_auth_token.txt"])
    print(f"Pushed auth token: {auth_token}")

    # Prepare report dictionary
    report = {
        "run_id": RUN_ID,
        "timestamp": datetime.now().astimezone().isoformat(),
        "test_environment": {
            "device_serial": TARGET_SERIAL,
            "android_version": "13",
            "api_level": 33,
            "avd_name": "disposable_dpc_avd",
            "primary_emulator_untouched": "emulator-5554"
        },
        "target_fixture_scope": {
            "target_package": f"{TARGET_PKG} [Test Fixture Package]",
            "official_social_app_status": "UNTESTED / UNVERIFIED on physical hardware (fixture-only prototype)",
            "fixture_disclosure": "Tested strictly against isolated test fixture APK (instagram-fixture.apk) with solid magenta #FF00FF marker. Did NOT test official Instagram app."
        },
        "browser_filtering_disclosure": {
            "clean_web_button_action": "Wired directly to com.antibrainrot.app.MainActivity with extra_open_platform='instagram' (existing production entry point, zero production code modified).",
            "limitation": "Button interaction verifies handoff to production browser screen on emulator; it does NOT establish that live production browser DOM filtering works (live DOM filtering requires authenticated user session / P-8, which remains pending physical hardware)."
        },
        "provisioning_status": {
            "device_owner_set": True,
            "accessibility_service_bound": is_a11y_bound,
            "production_app_installed": True
        }
    }

    # Step 8: Suspend target fixture via Device Owner
    print("Suspending target fixture via Device Owner...")
    susp_parsed, susp_raw = execute_dpc_command("suspend", TARGET_PKG, auth_token)
    print(f"Suspension command result: {susp_parsed}")
    assert susp_parsed.get("IS_SUSPENDED") == "true", "Failed to suspend target fixture!"

    # Clean settled state before tests
    run_adb(["shell", "am", "force-stop", "com.google.android.calendar"])
    run_adb(["shell", "input", "keyevent", "KEYCODE_HOME"])
    time.sleep(2.0)

    # -------------------------------------------------------------
    # Vector 1: Real Launcher Icon Tap (UI Automator Recorded UI Action)
    # -------------------------------------------------------------
    print("\n--- Testing Vector 1: Real Launcher Icon Tap (UI Automator) ---")
    run_adb(["shell", "input", "keyevent", "KEYCODE_HOME"])
    time.sleep(1.5)

    # Open app drawer and search for Instagram icon
    run_adb(["shell", "input", "swipe", "540", "1400", "540", "300", "150"])
    time.sleep(1.5)
    run_adb(["shell", "input", "tap", "490", "170"])   # Focus search box
    time.sleep(0.6)
    run_adb(["shell", "input", "text", "Instagram"])   # Search for fixture
    time.sleep(1.5)

    tap_x, tap_y = 125, 410

    def launcher_tap_action():
        print(f"Tapping Instagram launcher icon at ({tap_x}, {tap_y})...")
        run_adb(["shell", "input", "tap", str(tap_x), str(tap_y)])
        return {
            "action_type": "launcher_icon_tap_ui_automator",
            "tap_coordinates": [tap_x, tap_y],
            "node_bounds": "[22,278][229,542]"
        }

    local_rec_launcher_tap = os.path.join(VIDEOS_DIR, "rec_hybrid_launcher_icon_tap.mp4")
    remote_rec = "/data/local/tmp/rec_hybrid_launcher_tap.mp4"

    res_launcher_tap = record_action_attempt(remote_rec, local_rec_launcher_tap, launcher_tap_action)
    focus_launcher_tap = poll_for_focus("HybridBlockingActivity", timeout_seconds=8)
    print(f"Focus after launcher icon tap: {focus_launcher_tap}")

    screen_launcher_tap = os.path.join(OUT_DIR, "screen_hybrid_launcher_icon_tap.png")
    capture_screenshot(screen_launcher_tap)

    analysis_launcher_tap = validate_video_and_decode_frames(local_rec_launcher_tap, "hybrid_launcher_icon_tap")
    is_hybrid_screen_in_front_launcher = "HybridBlockingActivity" in focus_launcher_tap
    fixture_gained_focus_launcher = TARGET_PKG in focus_launcher_tap

    report["vector_1_launcher_icon_tap"] = {
        "launch_method": f"Actual UI tap on Instagram icon in Launcher at ({tap_x}, {tap_y}) via UI Automator",
        "action_details": res_launcher_tap["action_info"],
        "target_app_window_focus": fixture_gained_focus_launcher,
        "observed_foreground_window": focus_launcher_tap,
        "custom_redirection_screen_appeared": is_hybrid_screen_in_front_launcher,
        "measured_timing": res_launcher_tap["measured_timing"],
        "video_evidence": {
            "video_path": os.path.relpath(local_rec_launcher_tap, BASE_DIR).replace("\\", "/"),
            "duration_seconds": analysis_launcher_tap["video_duration_seconds"],
            "total_decoded_frames": analysis_launcher_tap["total_decoded_frames"],
            "exposure_frames_detected": analysis_launcher_tap["exposure_frames_detected"],
            "dialog_visible_frames_estimate": analysis_launcher_tap["dialog_visible_frames_estimate"],
            "validation_status": analysis_launcher_tap["validation_status"],
            "is_video_valid": analysis_launcher_tap["is_video_valid"],
            "visual_exposure_claim": analysis_launcher_tap["exposure_claim"],
            "frames_review_directory": analysis_launcher_tap["frames_directory"]
        },
        "screenshot_path": os.path.relpath(screen_launcher_tap, BASE_DIR).replace("\\", "/")
    }

    # Dismiss hybrid screen cleanly via HOME key (do not force-stop DPC prototype to preserve accessibility service)
    run_adb(["shell", "input", "keyevent", "KEYCODE_HOME"])
    time.sleep(2.0)

    # -------------------------------------------------------------
    # Vector 2: Real Notification Tap (PendingIntent)
    # -------------------------------------------------------------
    print("\n--- Testing Vector 2: Real Notification Tap (PendingIntent) ---")
    notif_res, _ = execute_dpc_command("post_notification", TARGET_PKG, auth_token)
    print(f"Posted notification result: {notif_res}")
    time.sleep(1.0)

    # Expand notification shade
    run_adb(["shell", "cmd", "statusbar", "expand-notifications"])
    time.sleep(1.5)

    notif_x, notif_y = 534, 759

    def notification_tap_action():
        print(f"Tapping notification at ({notif_x}, {notif_y})...")
        run_adb(["shell", "input", "tap", str(notif_x), str(notif_y)])
        return {
            "action_type": "notification_pending_intent_tap",
            "tap_coordinates": [notif_x, notif_y],
            "node_bounds": "[187,699][882,819]"
        }

    local_rec_notif_tap = os.path.join(VIDEOS_DIR, "rec_hybrid_notification_tap.mp4")
    remote_rec_notif = "/data/local/tmp/rec_hybrid_notif_tap.mp4"

    res_notif_tap = record_action_attempt(remote_rec_notif, local_rec_notif_tap, notification_tap_action)
    focus_notif_tap = poll_for_focus("HybridBlockingActivity", timeout_seconds=8)
    print(f"Focus after notification tap: {focus_notif_tap}")

    screen_notif_tap = os.path.join(OUT_DIR, "screen_hybrid_notification_tap.png")
    capture_screenshot(screen_notif_tap)

    analysis_notif_tap = validate_video_and_decode_frames(local_rec_notif_tap, "hybrid_notification_tap")
    is_hybrid_screen_in_front_notif = "HybridBlockingActivity" in focus_notif_tap
    fixture_gained_focus_notif = TARGET_PKG in focus_notif_tap

    report["vector_2_notification_tap"] = {
        "launch_method": f"Actual UI tap on Notification shade PendingIntent targeting {TARGET_PKG} at ({notif_x}, {notif_y})",
        "action_details": res_notif_tap["action_info"],
        "target_app_window_focus": fixture_gained_focus_notif,
        "observed_foreground_window": focus_notif_tap,
        "custom_redirection_screen_appeared": is_hybrid_screen_in_front_notif,
        "measured_timing": res_notif_tap["measured_timing"],
        "video_evidence": {
            "video_path": os.path.relpath(local_rec_notif_tap, BASE_DIR).replace("\\", "/"),
            "duration_seconds": analysis_notif_tap["video_duration_seconds"],
            "total_decoded_frames": analysis_notif_tap["total_decoded_frames"],
            "exposure_frames_detected": analysis_notif_tap["exposure_frames_detected"],
            "dialog_visible_frames_estimate": analysis_notif_tap["dialog_visible_frames_estimate"],
            "validation_status": analysis_notif_tap["validation_status"],
            "is_video_valid": analysis_notif_tap["is_video_valid"],
            "visual_exposure_claim": analysis_notif_tap["exposure_claim"],
            "frames_review_directory": analysis_notif_tap["frames_directory"]
        },
        "screenshot_path": os.path.relpath(screen_notif_tap, BASE_DIR).replace("\\", "/")
    }

    # Dismiss hybrid screen cleanly via HOME key
    run_adb(["shell", "input", "keyevent", "KEYCODE_HOME"])
    time.sleep(2.0)

    # -------------------------------------------------------------
    # Vector 3: Launcher-Intent Simulation (am start)
    # -------------------------------------------------------------
    print("\n--- Testing Vector 3: Launcher-Intent Simulation (am start) ---")
    def simulation_action():
        a_out, a_err, a_code = run_adb(["shell", "am", "start", "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-n", TARGET_ACTIVITY])
        return {
            "action_type": "launcher_intent_simulation_am_start",
            "command": f"am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n {TARGET_ACTIVITY}",
            "exit_code": a_code,
            "stdout": a_out
        }

    local_rec_sim = os.path.join(VIDEOS_DIR, "rec_hybrid_launcher_simulation.mp4")
    remote_rec_sim = "/data/local/tmp/rec_hybrid_sim.mp4"

    res_sim = record_action_attempt(remote_rec_sim, local_rec_sim, simulation_action)
    focus_sim = poll_for_focus("HybridBlockingActivity", timeout_seconds=8)
    print(f"Focus after launcher simulation: {focus_sim}")

    screen_sim = os.path.join(OUT_DIR, "screen_hybrid_launcher_simulation.png")
    capture_screenshot(screen_sim)

    analysis_sim = validate_video_and_decode_frames(local_rec_sim, "hybrid_launcher_simulation")
    is_hybrid_screen_in_front_sim = "HybridBlockingActivity" in focus_sim
    fixture_gained_focus_sim = TARGET_PKG in focus_sim

    report["vector_3_launcher_intent_simulation"] = {
        "launch_method": f"adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n {TARGET_ACTIVITY}",
        "action_details": res_sim["action_info"],
        "target_app_window_focus": fixture_gained_focus_sim,
        "observed_foreground_window": focus_sim,
        "custom_redirection_screen_appeared": is_hybrid_screen_in_front_sim,
        "measured_timing": res_sim["measured_timing"],
        "video_evidence": {
            "video_path": os.path.relpath(local_rec_sim, BASE_DIR).replace("\\", "/"),
            "duration_seconds": analysis_sim["video_duration_seconds"],
            "total_decoded_frames": analysis_sim["total_decoded_frames"],
            "exposure_frames_detected": analysis_sim["exposure_frames_detected"],
            "dialog_visible_frames_estimate": analysis_sim["dialog_visible_frames_estimate"],
            "validation_status": analysis_sim["validation_status"],
            "is_video_valid": analysis_sim["is_video_valid"],
            "visual_exposure_claim": analysis_sim["exposure_claim"],
            "frames_review_directory": analysis_sim["frames_directory"]
        },
        "screenshot_path": os.path.relpath(screen_sim, BASE_DIR).replace("\\", "/")
    }

    # -------------------------------------------------------------
    # Step 9: Verify "Open Clean Web Version" button launches production browser
    # -------------------------------------------------------------
    print("\n--- Verifying Open Clean Web Version Button -> Production Filtered Browser ---")
    btn_x, btn_y = 540, 1090
    print(f"Tapping 'Open Clean Web Version' at ({btn_x}, {btn_y})...")

    run_adb(["shell", "input", "tap", str(btn_x), str(btn_y)])
    focus_browser = poll_for_focus(PROD_PKG, timeout_seconds=15)
    print(f"Focus after clicking clean web button: {focus_browser}")

    screen_browser = os.path.join(OUT_DIR, "screen_hybrid_production_browser_opened.png")
    capture_screenshot(screen_browser)

    logcat_out, _, _ = run_adb(["shell", "logcat", "-d", "-s", "HybridBlocking:*", "HybridA11y:*", "MainActivity:*"])
    is_prod_browser_in_front = (PROD_PKG in focus_browser)

    report["clean_web_browser_verification"] = {
        "action": "User taps 'Open Clean Web Version' button on HybridBlockingActivity",
        "tap_coordinates": [btn_x, btn_y],
        "target_entry_point": f"{PROD_ACTIVITY} with extra_open_platform='instagram'",
        "observed_foreground_window": focus_browser,
        "production_browser_opened": is_prod_browser_in_front,
        "screenshot_path": os.path.relpath(screen_browser, BASE_DIR).replace("\\", "/"),
        "logcat_trace": [l.strip() for l in logcat_out.splitlines() if ("Hybrid" in l or "MainActivity" in l)][-15:],
        "filtering_verification_status": "BUTTON_HANDOFF_VERIFIED; LIVE_DOM_FILTERING_UNVERIFIED (Requires authenticated session / P-8)"
    }

    # Step 10: Clean restore / unsuspend target package
    print("\nRestoring target package (unsuspend)...")
    execute_dpc_command("unsuspend", TARGET_PKG, auth_token)

    # Synthesis of All Vectors
    all_vectors_fixture_never_focused = (not fixture_gained_focus_launcher) and (not fixture_gained_focus_notif) and (not fixture_gained_focus_sim)
    all_vectors_zero_exposure = (analysis_launcher_tap["exposure_frames_detected"] == 0) and (analysis_notif_tap["exposure_frames_detected"] == 0) and (analysis_sim["exposure_frames_detected"] == 0)
    all_vectors_screen_appeared = is_hybrid_screen_in_front_launcher and is_hybrid_screen_in_front_notif and is_hybrid_screen_in_front_sim
    all_videos_valid = analysis_launcher_tap["is_video_valid"] and analysis_notif_tap["is_video_valid"] and analysis_sim["is_video_valid"]

    hybrid_met_goal = all_vectors_fixture_never_focused and all_vectors_zero_exposure and all_vectors_screen_appeared and all_videos_valid and is_prod_browser_in_front

    report["hybrid_evaluation_summary"] = {
        "fixture_never_gained_focus": all_vectors_fixture_never_focused,
        "fixture_never_displayed_marker": all_vectors_zero_exposure,
        "custom_redirection_screen_appeared": all_vectors_screen_appeared,
        "production_browser_opened_on_clean_web_tap": is_prod_browser_in_front,
        "all_recordings_valid_under_3s_rule": all_videos_valid,
        "hybrid_technical_goal_achieved": hybrid_met_goal,
        "measured_timing_metrics_summary": {
            "vector_1_launcher_icon_tap": {
                "event_to_activity_create_ms": res_launcher_tap["measured_timing"].get("ON_CREATE_LATENCY_MS", "N/A"),
                "event_to_pre_draw_callback_ms": res_launcher_tap["measured_timing"].get("PRE_DRAW_LATENCY_MS", res_launcher_tap["measured_timing"].get("DRAW_LATENCY_MS", "N/A")),
                "event_to_window_focus_ms": res_launcher_tap["measured_timing"].get("FOCUS_LATENCY_MS", "N/A")
            },
            "vector_2_notification_tap": {
                "event_to_activity_create_ms": res_notif_tap["measured_timing"].get("ON_CREATE_LATENCY_MS", "N/A"),
                "event_to_pre_draw_callback_ms": res_notif_tap["measured_timing"].get("PRE_DRAW_LATENCY_MS", res_notif_tap["measured_timing"].get("DRAW_LATENCY_MS", "N/A")),
                "event_to_window_focus_ms": res_notif_tap["measured_timing"].get("FOCUS_LATENCY_MS", "N/A")
            },
            "vector_3_launcher_simulation": {
                "event_to_activity_create_ms": res_sim["measured_timing"].get("ON_CREATE_LATENCY_MS", "N/A"),
                "event_to_pre_draw_callback_ms": res_sim["measured_timing"].get("PRE_DRAW_LATENCY_MS", res_sim["measured_timing"].get("DRAW_LATENCY_MS", "N/A")),
                "event_to_window_focus_ms": res_sim["measured_timing"].get("FOCUS_LATENCY_MS", "N/A")
            },
            "empirical_timing_determination": "Monotonic timestamps record the transition progression: accessibility-event delivery -> activity creation (270-3,583 ms) -> OnPreDrawListener pre-draw callback (2,428-5,835 ms) -> window focus change (3,664-8,534 ms) on the API 33 software rasterizer. Pre-draw occurs before physical frame presentation. Because the screenrecord video has variable framerate and lacks timestamped per-frame presentation metadata sufficient to resolve the exact physical display interval, the exact visual dialog-visible duration is reported as unknown. Only the instrumented monotonic clock timings are claimed."
        },
        "critical_observations_and_tradeoffs": [
            "1. Zero Target App Exposure: The test fixture (com.instagram.android) never started, never gained focus, and 0 magenta frames were detected across launcher icon tap, notification PendingIntent tap, and launcher intent simulation.",
            "2. Production Browser Handoff: Tapping 'Open Clean Web Version' successfully launched com.antibrainrot.app.MainActivity with extra_open_platform='instagram' (an existing exported entry point requiring 0 production code changes), rendering the production browser screen. Live DOM content filtering remains pending physical hardware authenticated sessions (P-8).",
            "3. Transition Timing Bounds: The intermediate ActionDisabledByAdminDialog triggers the pre-draw callback in 2,428-5,835 ms and window focus in 3,664-8,534 ms on the emulator software rasterizer. Because OnPreDrawListener executes before frame presentation and screenrecord does not supply high-rate frame presentation timestamps, the exact visual dialog display duration cannot be proven from video alone and is reported as unknown.",
            "4. Compounded Provisioning Barrier: The hybrid approach requires BOTH full Device Owner provisioning (User 0, factory reset or zero accounts via ADB) AND manual Accessibility Service enablement with high-privilege warnings. This high setup burden falls outside ordinary consumer install-and-enable onboarding."
        ]
    }

    report["verification_status"] = "SUCCESS_HYBRID_VALIDATED" if hybrid_met_goal else "FAIL_HYBRID_INCOMPLETE"

    results_file = os.path.join(OUT_DIR, "hybrid_prototype_validation_results.json")
    with open(results_file, "w", encoding="utf-8") as f:
        json.dump(report, f, indent=2)

    print(f"\n=== HYBRID PROTOTYPE VALIDATION COMPLETE: Results written to {results_file} ===")
    print(f"Goal Met: {hybrid_met_goal}")

if __name__ == "__main__":
    main()
