import subprocess
import time
import xml.etree.ElementTree as ET
import re
import os
import sys

ADB = r"C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
DEVICE_SERIAL = "P2228J001966"
EVIDENCE_DIR = r"D:\Documents\GitHub\whatever\brainrot\verification_evidence"
FRAMES_DIR = os.path.join(EVIDENCE_DIR, "demo_frames")
RAW_MP4_LOCAL = os.path.join(EVIDENCE_DIR, "instagram_matiks_demo_raw.mp4")
MUTED_MP4_LOCAL = os.path.join(EVIDENCE_DIR, "instagram_matiks_demo_25s_muted.mp4")
REEL_URL = "https://www.instagram.com/reel/DfhCob9NQ6F/"

def adb_shell(cmd_list):
    full_cmd = [ADB, "-s", DEVICE_SERIAL, "shell"] + cmd_list
    res = subprocess.run(full_cmd, capture_output=True, text=True)
    return res.stdout.strip()

def get_focus():
    full_cmd = [ADB, "-s", DEVICE_SERIAL, "shell", "dumpsys", "window"]
    res = subprocess.run(full_cmd, capture_output=True, text=True)
    lines = [line.strip() for line in res.stdout.splitlines() if "mCurrentFocus" in line or "mFocusedApp" in line]
    return "\n".join(lines)

def dump_ui(filename="ui_temp.xml"):
    adb_shell(["uiautomator", "dump", "/sdcard/ui_temp.xml"])
    subprocess.run([ADB, "-s", DEVICE_SERIAL, "pull", "/sdcard/ui_temp.xml", filename], capture_output=True)
    if not os.path.exists(filename):
        raise RuntimeError("Failed to pull UI dump XML!")
    return ET.parse(filename)

def find_node(tree, text_predicate):
    for node in tree.iter():
        text = node.attrib.get("text", "")
        desc = node.attrib.get("content-desc", "")
        if text_predicate(text) or text_predicate(desc):
            bounds_str = node.attrib.get("bounds", "")
            m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds_str)
            if m:
                x1, y1, x2, y2 = map(int, m.groups())
                return (x1 + x2) // 2, (y1 + y2) // 2, bounds_str, text or desc
    return None

def wait_for_node(text_predicate, max_timeout=8.0, step=0.4, desc="target node"):
    start = time.time()
    while time.time() - start < max_timeout:
        try:
            tree = dump_ui()
            node = find_node(tree, text_predicate)
            if node:
                return node
        except Exception as e:
            print("dump_ui warning:", e)
        time.sleep(step)
    raise RuntimeError(f"Timed out waiting for {desc} after {max_timeout}s")

def ensure_accessibility():
    print("Ensuring accessibility service is bound...")
    adb_shell(["settings", "put", "secure", "enabled_accessibility_services", "com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService"])
    adb_shell(["settings", "put", "secure", "accessibility_enabled", "1"])
    for i in range(10):
        out = adb_shell(["dumpsys", "accessibility"])
        if "Bound services" in out and "AntiBrainrot" in out:
            print("Accessibility service confirmed bound.")
            return True
        time.sleep(0.5)
    print("WARNING: Accessibility service may still be binding...")
    return False

def main():
    os.makedirs(FRAMES_DIR, exist_ok=True)
    print("=== Starting Full Physical Device Instagram & Matiks Demo Recording ===")
    print(f"Device: {DEVICE_SERIAL} (Nothing Phone 1)")
    print(f"Reel URL: {REEL_URL}")

    # 1. Wake & unlock
    adb_shell(["input", "keyevent", "224"])
    adb_shell(["wm", "dismiss-keyguard"])

    # 2. Return home and stop third party apps (keep AntiBrainrot service alive!)
    adb_shell(["am", "force-stop", "com.instagram.android"])
    adb_shell(["am", "force-stop", "com.matiks.app"])
    adb_shell(["input", "keyevent", "3"])  # Home
    time.sleep(1.0)

    # 3. Ensure accessibility service bound
    ensure_accessibility()

    # 4. Clean remote file
    adb_shell(["rm", "-f", "/sdcard/instagram_matiks_demo_raw.mp4"])

    # 5. Start screen recording
    print("Starting screen recording on device...")
    rec_start = time.time()
    rec_proc = subprocess.Popen([
        ADB, "-s", DEVICE_SERIAL, "shell",
        "screenrecord", "--size", "900x2000", "--bit-rate", "8M", "/sdcard/instagram_matiks_demo_raw.mp4"
    ])
    time.sleep(1.5)  # Let recorder initialize

    # --- FLOW 1: Native Instagram App Blocking ---
    print("\n[Flow 1] Launching official Instagram app...")
    adb_shell(["am", "start", "-n", "com.instagram.android/com.instagram.android.activity.MainTabActivity"])
    
    target1 = wait_for_node(lambda t: "open matiks" in t.lower(), max_timeout=8.0, desc="'Open Matiks' button")
    cx1, cy1, b1, l1 = target1
    print(f"Located '{l1}' at ({cx1}, {cy1}) bounds {b1}.")
    print("Holding 2.5s on 'Instagram is blocked' screen...")
    time.sleep(1.5)
    f1_block_timestamp = time.time() - rec_start
    time.sleep(1.0)

    print(f"Dynamically tapping '{l1}' at ({cx1}, {cy1})...")
    adb_shell(["input", "tap", str(cx1), str(cy1)])

    # Poll until Matiks is focused
    matiks_focused = False
    for _ in range(15):
        time.sleep(0.3)
        if "com.matiks.app" in get_focus():
            matiks_focused = True
            break
    if not matiks_focused:
        raise RuntimeError("Flow 1: Matiks did not gain focus after button tap!")
    print("Matiks focused! Holding 2.5s for Matiks to settle...")
    time.sleep(1.5)
    f1_matiks_timestamp = time.time() - rec_start
    time.sleep(1.0)

    # Return home
    print("Returning home between flows...")
    adb_shell(["input", "keyevent", "3"])
    time.sleep(1.0)

    # --- FLOW 2: In-App Browser Single Reel & Next-Reel Blocking ---
    print("\n[Flow 2] Opening direct Reel in Anti-Brainrot browser...")
    adb_shell(["am", "start", "-n", "com.antibrainrot.app/.MainActivity",
               "--es", "extra_open_platform", "instagram",
               "--es", "extra_open_url", REEL_URL])
    
    print("Waiting 3.0s for shared Reel to load and play...")
    time.sleep(2.0)
    f2_reel_timestamp = time.time() - rec_start
    time.sleep(1.0)

    print("Swiping up to advance to next Reel (540, 1600 -> 540, 600)...")
    adb_shell(["input", "swipe", "540", "1600", "540", "600", "250"])
    
    target2 = wait_for_node(lambda t: "open matiks" in t.lower(), max_timeout=8.0, desc="'Open Matiks' button")
    cx2, cy2, b2, l2 = target2
    print(f"Located '{l2}' at ({cx2}, {cy2}) bounds {b2}.")
    print("Holding 2.5s on 'Reels are blocked' screen...")
    time.sleep(1.5)
    f2_block_timestamp = time.time() - rec_start
    time.sleep(1.0)

    print(f"Dynamically tapping '{l2}' at ({cx2}, {cy2})...")
    adb_shell(["input", "tap", str(cx2), str(cy2)])

    # Poll until Matiks is focused
    matiks_browser_focused = False
    for _ in range(15):
        time.sleep(0.3)
        focus_curr = get_focus()
        if "com.matiks.app" in focus_curr:
            matiks_browser_focused = True
            break
    if not matiks_browser_focused:
        raise RuntimeError("Flow 2: Matiks did not gain focus after browser block tap!")
    print(f"Matiks focused from browser ({focus_curr})! Holding 3.0s for Matiks to render...")
    time.sleep(2.0)
    f2_matiks_timestamp = time.time() - rec_start
    time.sleep(1.0)

    total_duration = time.time() - rec_start
    print(f"\nAll flows executed successfully in {total_duration:.1f}s.")

    # Stop recording gracefully
    print("Stopping recording...")
    adb_shell(["pkill", "-2", "screenrecord"])
    time.sleep(2.5)
    rec_proc.terminate()
    try:
        rec_proc.wait(timeout=5)
    except:
        rec_proc.kill()

    # Pull recording
    print(f"Pulling raw recording to {RAW_MP4_LOCAL}...")
    if os.path.exists(RAW_MP4_LOCAL):
        os.remove(RAW_MP4_LOCAL)
    res = subprocess.run([ADB, "-s", DEVICE_SERIAL, "pull", "/sdcard/instagram_matiks_demo_raw.mp4", RAW_MP4_LOCAL], capture_output=True, text=True)
    print("Pull output:", res.stdout, res.stderr)

    if not os.path.exists(RAW_MP4_LOCAL) or os.path.getsize(RAW_MP4_LOCAL) == 0:
        raise RuntimeError("Raw recording missing or empty!")
    raw_size = os.path.getsize(RAW_MP4_LOCAL)
    print(f"Raw recording pulled: {raw_size:,} bytes")

    # Generate clean muted demo video
    print(f"Encoding clean muted demo video to {MUTED_MP4_LOCAL}...")
    if os.path.exists(MUTED_MP4_LOCAL):
        os.remove(MUTED_MP4_LOCAL)

    ffmpeg_cmd = [
        "ffmpeg", "-y", "-i", RAW_MP4_LOCAL,
        "-an",
        "-c:v", "libx264",
        "-pix_fmt", "yuv420p",
        "-movflags", "+faststart",
        MUTED_MP4_LOCAL
    ]
    subprocess.run(ffmpeg_cmd, check=True, capture_output=True)
    muted_size = os.path.getsize(MUTED_MP4_LOCAL)
    print(f"Muted demo video created: {muted_size:,} bytes")

    # Check video probe
    probe = subprocess.run([
        "ffprobe", "-v", "error", "-show_entries",
        "format=duration:stream=width,height,r_frame_rate,nb_read_frames",
        "-count_frames", "-of", "default=noprint_wrappers=1", MUTED_MP4_LOCAL
    ], capture_output=True, text=True)
    print("Muted video info:\n" + probe.stdout.strip())

    # Extract verification frames
    print("\nExtracting 5 verification frames from the video...")
    keyframes = [
        ("01_native_blocked.png", f1_block_timestamp),
        ("02_matiks_from_native.png", f1_matiks_timestamp),
        ("03_shared_reel_playing.png", f2_reel_timestamp),
        ("04_next_reel_blocked.png", f2_block_timestamp),
        ("05_matiks_from_browser.png", f2_matiks_timestamp),
    ]

    for fname, timestamp in keyframes:
        out_path = os.path.join(FRAMES_DIR, fname)
        if os.path.exists(out_path):
            os.remove(out_path)
        extract_cmd = [
            "ffmpeg", "-y", "-ss", f"{timestamp:.2f}",
            "-i", MUTED_MP4_LOCAL,
            "-frames:v", "1",
            "-q:v", "2",
            out_path
        ]
        subprocess.run(extract_cmd, check=True, capture_output=True)
        sz = os.path.getsize(out_path) if os.path.exists(out_path) else 0
        print(f"  Frame {fname} extracted at {timestamp:.2f}s ({sz:,} bytes)")

    print("\n=== Demo and Evidence Generation Finished Successfully! ===")

if __name__ == "__main__":
    main()
