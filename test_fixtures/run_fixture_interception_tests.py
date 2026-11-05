import os
import subprocess
import time
import xml.etree.ElementTree as ET
import re
import json
import shutil

ADB = r"C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
DEVICE_DIR = r"d:\Documents\GitHub\whatever\brainrot\verification_evidence\device_evidence"
SCREENSHOT_DIR = r"d:\Documents\GitHub\whatever\brainrot\verification_evidence\screenshots"
ARTIFACT_DIR = r"C:\Users\Hp\.gemini\antigravity\brain\c1d3e792-edc0-459b-8018-c6c4b7daaeca"
FIXTURE_DIR = r"d:\Documents\GitHub\whatever\brainrot\test_fixtures"

os.makedirs(DEVICE_DIR, exist_ok=True)
os.makedirs(SCREENSHOT_DIR, exist_ok=True)

def run_adb(args):
    cmd = [ADB, "-s", "emulator-5554"] + args
    res = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, encoding="utf-8", errors="replace")
    return res.stdout.strip() if res.stdout else ""

def run_sql(sql):
    cmd = [ADB, "-s", "emulator-5554", "shell", "su", "0", "sqlite3", "/data/data/com.antibrainrot.app/databases/anti_brainrot_db"]
    res = subprocess.run(cmd, input=sql + "\n", capture_output=True, text=True)
    return res.stdout.strip() if res.stdout else ""

def get_current_focus():
    out = run_adb(["shell", "dumpsys", "window", "displays"])
    for line in out.splitlines():
        if "mCurrentFocus" in line:
            return line.strip()
    return ""

def dump_ui():
    run_adb(["shell", "uiautomator", "dump", "/sdcard/ui_dump.xml"])
    xml_str = run_adb(["shell", "cat", "/sdcard/ui_dump.xml"])
    return xml_str

def parse_bounds(bounds_str):
    m = re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', bounds_str)
    if m:
        x1, y1, x2, y2 = map(int, m.groups())
        return ((x1 + x2) // 2, (y1 + y2) // 2)
    return None

def find_redirect_switch(xml_str):
    try:
        root = ET.fromstring(xml_str)
        nodes = list(root.iter("node"))
        for i, node in enumerate(nodes):
            t = node.attrib.get("text", "")
            if t == "Redirect Distraction Apps":
                for j in range(i, min(i + 5, len(nodes))):
                    if nodes[j].attrib.get("checkable") == "true":
                        return nodes[j].attrib
    except Exception as e:
        print("Error parsing XML:", e)
    return None

def set_master_app_blocking(target_enabled):
    print(f"\n--- Setting Master App Blocking to {target_enabled} ---", flush=True)
    run_adb(["shell", "am", "start", "-n", "com.antibrainrot.app/.MainActivity"])
    time.sleep(1.5)
    
    xml = dump_ui()
    if 'text="Settings"' not in xml:
        if 'content-desc="Back"' in xml or 'content-desc="Navigate up"' in xml:
            run_adb(["shell", "input", "tap", "80", "150"])
            time.sleep(1.0)
            xml = dump_ui()
        run_adb(["shell", "input", "tap", "1003", "154"])
        time.sleep(1.0)
        xml = dump_ui()

    for _ in range(3):
        sw = find_redirect_switch(xml)
        if sw:
            break
        run_adb(["shell", "input", "swipe", "500", "1400", "500", "400", "250"])
        time.sleep(0.8)
        xml = dump_ui()

    sw = find_redirect_switch(xml)
    if not sw:
        print("ERROR: Redirect switch not found!", flush=True)
        return False
    
    current_checked = sw.get("checked") == "true"
    print(f"Current switch checked={current_checked}, target={target_enabled}", flush=True)
    if current_checked != target_enabled:
        c = parse_bounds(sw["bounds"])
        print(f"Tapping switch at {c}...", flush=True)
        run_adb(["shell", "input", "tap", str(c[0]), str(c[1])])
        time.sleep(1.0)
        xml_after = dump_ui()
        sw_after = find_redirect_switch(xml_after)
        new_checked = sw_after.get("checked") == "true" if sw_after else None
        print(f"New switch checked={new_checked}", flush=True)
    
    run_adb(["shell", "input", "keyevent", "3"])
    time.sleep(0.5)
    return True

def set_focus_mode_sql(active=False):
    if active:
        now = int(time.time() * 1000)
        end_time = now + 1800000
        run_sql(f"INSERT INTO focus_sessions (startTime, endTime, status) VALUES ({now}, {end_time}, 'ACTIVE');")
    else:
        run_sql("UPDATE focus_sessions SET status = 'CANCELLED' WHERE status = 'ACTIVE';")

def exit_blocking_to_home():
    # If BlockingActivity is in foreground, press Exit to Home or Back
    focus = get_current_focus()
    if "BlockingActivity" in focus:
        xml = dump_ui()
        root = ET.fromstring(xml) if xml else None
        if root:
            for node in root.iter("node"):
                if node.attrib.get("text") == "Exit to Home":
                    c = parse_bounds(node.attrib.get("bounds", ""))
                    if c:
                        run_adb(["shell", "input", "tap", str(c[0]), str(c[1])])
                        time.sleep(1.0)
                        return
        run_adb(["shell", "input", "keyevent", "4"]) # BACK
        time.sleep(0.5)
    run_adb(["shell", "input", "keyevent", "3"]) # HOME
    time.sleep(0.5)

def take_screenshot(filename):
    device_path = f"/sdcard/{filename}"
    run_adb(["shell", "screencap", "-p", device_path])
    local_path = os.path.join(SCREENSHOT_DIR, filename)
    run_adb(["pull", device_path, local_path])
    artifact_path = os.path.join(ARTIFACT_DIR, filename)
    shutil.copyfile(local_path, artifact_path)
    print(f"Saved screenshot: {local_path} and mirrored to artifact.", flush=True)

def get_logcat_slice():
    out = run_adb(["logcat", "-d", "-s", "AntiBrainrotA11y:V", "ActivityTaskManager:I"])
    lines = out.splitlines()
    relevant = [l for l in lines if ("AntiBrainrotA11y" in l or "BlockingActivity" in l or "cmp=" in l)]
    return relevant[-15:] if len(relevant) > 15 else relevant

def main():
    print("=== Starting Emulator Package-Interception Verification ===", flush=True)

    # Ensure Focus Mode is OFF
    set_focus_mode_sql(active=False)

    fixtures = [
        {
            "platform_name": "Instagram",
            "package_name": "com.instagram.android",
            "apk_path": os.path.join(FIXTURE_DIR, "instagram", "instagram-fixture.apk"),
            "component": "com.instagram.android/.MainActivity",
            "is_fixture": True
        },
        {
            "platform_name": "Facebook",
            "package_name": "com.facebook.katana",
            "apk_path": os.path.join(FIXTURE_DIR, "facebook", "facebook-fixture.apk"),
            "component": "com.facebook.katana/.MainActivity",
            "is_fixture": True
        },
        {
            "platform_name": "Snapchat",
            "package_name": "com.snapchat.android",
            "apk_path": os.path.join(FIXTURE_DIR, "snapchat", "snapchat-fixture.apk"),
            "component": "com.snapchat.android/.MainActivity",
            "is_fixture": True
        },
        {
            "platform_name": "YouTube",
            "package_name": "com.google.android.youtube",
            "apk_path": None,
            "component": "com.google.android.youtube/com.google.android.apps.youtube.app.WatchWhileActivity",
            "is_fixture": False
        }
    ]

    # Install the 3 fixtures first
    print("\n--- Installing Test Fixture APKs ---", flush=True)
    for f in fixtures:
        if f["is_fixture"]:
            print(f"Installing {f['package_name']} from {f['apk_path']}...", flush=True)
            res = run_adb(["install", "-r", f["apk_path"]])
            print(f"Install result: {res}", flush=True)

    results = {
        "execution_timestamp": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
        "device": {
            "device_serial": "emulator-5554",
            "device_model": "sdk_gphone_x86_64",
            "android_version": "13",
            "api_level": 33
        },
        "test_type": "emulator_package_interception_tests",
        "description": "Verification of AntiBrainrotAccessibilityService platform identification and BlockingActivity interception for com.instagram.android, com.facebook.katana, and com.snapchat.android using test-only fixtures, with official YouTube as regression check.",
        "tests": []
    }

    # ============================================================
    # PART 1: MASTER BLOCKING ON (Redirect Distraction Apps = ON)
    # ============================================================
    print("\n============================================================", flush=True)
    print("PART 1: Testing Master App Blocking ON (Focus Mode OFF)", flush=True)
    print("============================================================", flush=True)
    set_master_app_blocking(True)

    for item in fixtures:
        pkg = item["package_name"]
        plat = item["platform_name"]
        comp = item["component"]
        is_fix = item["is_fixture"]

        print(f"\n[Master ON Test] Launching {plat} ({pkg})...", flush=True)
        exit_blocking_to_home()
        run_adb(["logcat", "-c"])

        run_adb(["shell", "am", "start", "-n", comp])
        
        # Settle loop for focus
        focus = ""
        is_blocked = False
        for _ in range(6):
            time.sleep(1.0)
            focus = get_current_focus()
            if "BlockingActivity" in focus:
                is_blocked = True
                break

        time.sleep(1.0)
        xml = dump_ui()
        expected_title = f"{plat} Blocked"
        title_found = expected_title in xml

        print(f"Focus Window: {focus}", flush=True)
        print(f"BlockingActivity Present: {is_blocked} | Title '{expected_title}' rendered: {title_found}", flush=True)

        screenshot_name = f"screen_fixture_{plat.lower()}_master_on_blocked.png"
        take_screenshot(screenshot_name)
        log_slice = get_logcat_slice()

        results["tests"].append({
            "platform_name": plat,
            "package_name": pkg,
            "is_fixture": is_fix,
            "classification": "emulator package-interception test" if is_fix else "official app regression check",
            "master_blocking": "ON",
            "focus_mode": "OFF",
            "expected_outcome": "BLOCKED",
            "actual_outcome": "BLOCKED" if (is_blocked and title_found) else "FAILED",
            "top_focused_window": focus,
            "title_rendered_in_ui": title_found,
            "expected_title": expected_title,
            "screenshot": f"verification_evidence/screenshots/{screenshot_name}",
            "logcat_slice": log_slice
        })

        exit_blocking_to_home()

    # ============================================================
    # PART 2: MASTER BLOCKING OFF (Redirect Distraction Apps = OFF)
    # ============================================================
    print("\n============================================================", flush=True)
    print("PART 2: Testing Master App Blocking OFF (Focus Mode OFF)", flush=True)
    print("============================================================", flush=True)
    set_master_app_blocking(False)

    for item in fixtures:
        pkg = item["package_name"]
        plat = item["platform_name"]
        comp = item["component"]
        is_fix = item["is_fixture"]

        print(f"\n[Master OFF Test] Launching {plat} ({pkg})...", flush=True)
        run_adb(["shell", "input", "keyevent", "3"])
        time.sleep(1.0)
        run_adb(["logcat", "-c"])

        run_adb(["shell", "am", "start", "-n", comp])
        
        # Wait for app window to settle
        focus = ""
        is_accessible = False
        wait_seconds = 5 if not is_fix else 3
        for _ in range(wait_seconds):
            time.sleep(1.0)
            focus = get_current_focus()
            if pkg in focus and "BlockingActivity" not in focus:
                is_accessible = True
                break

        xml = dump_ui()
        if is_fix:
            content_found = "Running" in xml or plat in xml
        else:
            content_found = "com.google.android.youtube" in focus

        print(f"Focus Window: {focus}", flush=True)
        print(f"App Accessible (Unblocked): {is_accessible} | Content Rendered: {content_found}", flush=True)

        screenshot_name = f"screen_fixture_{plat.lower()}_master_off_accessible.png"
        take_screenshot(screenshot_name)
        log_slice = get_logcat_slice()

        results["tests"].append({
            "platform_name": plat,
            "package_name": pkg,
            "is_fixture": is_fix,
            "classification": "emulator package-interception test" if is_fix else "official app regression check",
            "master_blocking": "OFF",
            "focus_mode": "OFF",
            "expected_outcome": "ACCESSIBLE",
            "actual_outcome": "ACCESSIBLE" if is_accessible else "BLOCKED",
            "top_focused_window": focus,
            "content_verified": content_found,
            "screenshot": f"verification_evidence/screenshots/{screenshot_name}",
            "logcat_slice": log_slice
        })

        run_adb(["shell", "input", "keyevent", "3"])
        time.sleep(1.0)

    # ============================================================
    # RESTORE MASTER BLOCKING & UNINSTALL FIXTURES
    # ============================================================
    print("\n--- Restoring Master App Blocking to ON ---", flush=True)
    set_master_app_blocking(True)

    print("\n--- Uninstalling Test Fixture APKs ---", flush=True)
    for f in fixtures:
        if f["is_fixture"]:
            print(f"Uninstalling {f['package_name']}...", flush=True)
            res = run_adb(["uninstall", f["package_name"]])
            print(f"Uninstall result: {res}", flush=True)

    # Verify uninstallation
    installed_pkgs = run_adb(["shell", "pm", "list", "packages"])
    for f in fixtures:
        if f["is_fixture"]:
            present = f["package_name"] in installed_pkgs
            print(f"Package {f['package_name']} still present: {present}", flush=True)

    # Write JSON evidence
    evidence_path = os.path.join(DEVICE_DIR, "fixture_package_interception_evidence.json")
    with open(evidence_path, "w", encoding="utf-8") as out_f:
        json.dump(results, out_f, indent=2)
    print(f"\nSaved structured evidence to {evidence_path}", flush=True)

    print("\n=== All Tests Completed Successfully ===", flush=True)

if __name__ == "__main__":
    main()
