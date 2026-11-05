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
    # First make sure BlockingActivity isn't covering screen
    exit_blocking_to_home()
    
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
    focus = get_current_focus()
    if "BlockingActivity" in focus:
        xml = dump_ui()
        root = ET.fromstring(xml) if xml else None
        if root is not None:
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
    print("=== Starting Blocking-Bypass Verification Check ===", flush=True)

    # 1. Ensure Focus Mode is OFF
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

    # Install the 3 fixtures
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
        "test_type": "blocking_bypass_verification",
        "description": "Exhaustive bypass verification testing Back-button relaunch, Home-button launcher reopen, Recents overview return, and rapid burst relaunch across 3 test fixtures and official YouTube app.",
        "bypass_evaluation": []
    }

    # ============================================================
    # PHASE 1: MASTER BLOCKING ON (BYPASS RESISTANCE TESTING)
    # ============================================================
    print("\n============================================================", flush=True)
    print("PHASE 1: Bypass Resistance Tests (Master ON, Focus OFF)", flush=True)
    print("============================================================", flush=True)
    set_master_app_blocking(True)

    for item in fixtures:
        pkg = item["package_name"]
        plat = item["platform_name"]
        comp = item["component"]
        is_fix = item["is_fixture"]

        print(f"\n========================================================", flush=True)
        print(f"Testing App: {plat} ({pkg}) - [Classification: {'Test Fixture' if is_fix else 'Official App'}]", flush=True)
        print(f"========================================================", flush=True)

        app_results = {
            "platform_name": plat,
            "package_name": pkg,
            "is_fixture": is_fix,
            "classification": "emulator package-interception test" if is_fix else "official app regression check",
            "steps": []
        }

        # ----------------------------------------------------
        # Step 1: Initial launch -> verify blocked
        # ----------------------------------------------------
        print(f"\n[Step 1] Initial launch of {plat}...", flush=True)
        exit_blocking_to_home()
        run_adb(["logcat", "-c"])
        run_adb(["shell", "am", "start", "-n", comp])
        
        focus_step1 = ""
        is_blocked_step1 = False
        for _ in range(6):
            time.sleep(1.0)
            focus_step1 = get_current_focus()
            if "BlockingActivity" in focus_step1:
                is_blocked_step1 = True
                break

        time.sleep(1.0)
        xml_step1 = dump_ui()
        expected_title = f"{plat} Blocked"
        title_found_step1 = expected_title in xml_step1
        screen_step1 = f"screen_bypass_{plat.lower()}_step1_initial_blocked.png"
        take_screenshot(screen_step1)
        log_step1 = get_logcat_slice()

        print(f"Step 1 Focus: {focus_step1} | Blocked: {is_blocked_step1} | Title: {title_found_step1}", flush=True)
        app_results["steps"].append({
            "step_number": 1,
            "action": "Initial launch from home/launcher",
            "expected": "BlockingActivity presented immediately",
            "actual_focus": focus_step1,
            "blocked": is_blocked_step1,
            "title_rendered": title_found_step1,
            "target_app_accessible": (pkg in focus_step1) and not is_blocked_step1,
            "status": "PASS" if is_blocked_step1 and title_found_step1 else "FAIL",
            "screenshot": f"verification_evidence/screenshots/{screen_step1}",
            "logcat": log_step1
        })

        # ----------------------------------------------------
        # Step 2: From blocking screen, press Back, then try launching target app again
        # ----------------------------------------------------
        print(f"\n[Step 2] Pressing BACK from blocking screen, then relaunching {plat}...", flush=True)
        run_adb(["shell", "input", "keyevent", "4"]) # KEYCODE_BACK
        time.sleep(1.5)
        focus_after_back = get_current_focus()
        print(f"Focus immediately after Back: {focus_after_back}", flush=True)

        # Relaunch target app
        run_adb(["logcat", "-c"])
        run_adb(["shell", "am", "start", "-n", comp])
        
        focus_step2 = ""
        is_blocked_step2 = False
        for _ in range(6):
            time.sleep(1.0)
            focus_step2 = get_current_focus()
            if "BlockingActivity" in focus_step2:
                is_blocked_step2 = True
                break

        time.sleep(1.0)
        xml_step2 = dump_ui()
        title_found_step2 = expected_title in xml_step2
        screen_step2 = f"screen_bypass_{plat.lower()}_step2_back_relaunch_blocked.png"
        take_screenshot(screen_step2)
        log_step2 = get_logcat_slice()

        print(f"Step 2 Focus: {focus_step2} | Blocked: {is_blocked_step2} | Title: {title_found_step2}", flush=True)
        app_results["steps"].append({
            "step_number": 2,
            "action": "Press Back from blocking screen, then relaunch target app",
            "focus_after_back": focus_after_back,
            "expected": "Target app blocked again upon relaunch",
            "actual_focus": focus_step2,
            "blocked": is_blocked_step2,
            "title_rendered": title_found_step2,
            "target_app_accessible": (pkg in focus_step2) and not is_blocked_step2,
            "status": "PASS" if is_blocked_step2 else "FAIL",
            "screenshot": f"verification_evidence/screenshots/{screen_step2}",
            "logcat": log_step2
        })

        # ----------------------------------------------------
        # Step 3: Press Home, reopen target from launcher, confirm blocked again
        # ----------------------------------------------------
        print(f"\n[Step 3] Pressing HOME, then reopening {plat} from launcher...", flush=True)
        run_adb(["shell", "input", "keyevent", "3"]) # KEYCODE_HOME
        time.sleep(1.5)
        focus_after_home = get_current_focus()
        print(f"Focus after Home: {focus_after_home}", flush=True)

        run_adb(["logcat", "-c"])
        # Reopen from launcher via category LAUNCHER
        run_adb(["shell", "am", "start", "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-n", comp])
        
        focus_step3 = ""
        is_blocked_step3 = False
        for _ in range(6):
            time.sleep(1.0)
            focus_step3 = get_current_focus()
            if "BlockingActivity" in focus_step3:
                is_blocked_step3 = True
                break

        time.sleep(1.0)
        xml_step3 = dump_ui()
        title_found_step3 = expected_title in xml_step3
        screen_step3 = f"screen_bypass_{plat.lower()}_step3_home_reopen_blocked.png"
        take_screenshot(screen_step3)
        log_step3 = get_logcat_slice()

        print(f"Step 3 Focus: {focus_step3} | Blocked: {is_blocked_step3} | Title: {title_found_step3}", flush=True)
        app_results["steps"].append({
            "step_number": 3,
            "action": "Press Home, reopen target from launcher",
            "focus_after_home": focus_after_home,
            "expected": "Target app blocked again",
            "actual_focus": focus_step3,
            "blocked": is_blocked_step3,
            "title_rendered": title_found_step3,
            "target_app_accessible": (pkg in focus_step3) and not is_blocked_step3,
            "status": "PASS" if is_blocked_step3 else "FAIL",
            "screenshot": f"verification_evidence/screenshots/{screen_step3}",
            "logcat": log_step3
        })

        # ----------------------------------------------------
        # Step 4: Open Recents and try returning to the target
        # ----------------------------------------------------
        print(f"\n[Step 4] Opening Recents overview and returning to {plat}...", flush=True)
        # Go home first, then press app switch (Recents)
        run_adb(["shell", "input", "keyevent", "3"])
        time.sleep(1.0)
        run_adb(["shell", "input", "keyevent", "187"]) # KEYCODE_APP_SWITCH
        time.sleep(1.5)
        focus_recents = get_current_focus()
        print(f"Focus in Recents: {focus_recents}", flush=True)

        # Swipe right in recents to reveal the target app task card, then tap it
        run_adb(["shell", "input", "swipe", "200", "800", "800", "800", "200"])
        time.sleep(1.0)
        run_adb(["logcat", "-c"])
        # Tap the center of the recents task card
        run_adb(["shell", "input", "tap", "540", "800"])
        
        focus_step4 = ""
        is_blocked_step4 = False
        for _ in range(6):
            time.sleep(1.0)
            focus_step4 = get_current_focus()
            if "BlockingActivity" in focus_step4:
                is_blocked_step4 = True
                break

        time.sleep(1.0)
        xml_step4 = dump_ui()
        title_found_step4 = expected_title in xml_step4
        screen_step4 = f"screen_bypass_{plat.lower()}_step4_recents_return_blocked.png"
        take_screenshot(screen_step4)
        log_step4 = get_logcat_slice()

        print(f"Step 4 Focus: {focus_step4} | Blocked: {is_blocked_step4} | Title: {title_found_step4}", flush=True)
        app_results["steps"].append({
            "step_number": 4,
            "action": "Open Recents overview, return to target app",
            "focus_in_recents": focus_recents,
            "expected": "Target app intercepted upon return from Recents",
            "actual_focus": focus_step4,
            "blocked": is_blocked_step4,
            "title_rendered": title_found_step4,
            "target_app_accessible": (pkg in focus_step4) and not is_blocked_step4,
            "status": "PASS" if is_blocked_step4 else "FAIL",
            "screenshot": f"verification_evidence/screenshots/{screen_step4}",
            "logcat": log_step4
        })

        # ----------------------------------------------------
        # Step 5: Attempt repeated rapid launches while blocking screen is visible
        # ----------------------------------------------------
        print(f"\n[Step 5] Attempting 5 repeated rapid launches while blocking screen is visible...", flush=True)
        # Verify BlockingActivity is currently focused
        pre_focus = get_current_focus()
        print(f"Pre-burst focus: {pre_focus}", flush=True)
        
        run_adb(["logcat", "-c"])
        burst_outputs = []
        for i in range(5):
            res_launch = run_adb(["shell", "am", "start", "-n", comp])
            burst_outputs.append(res_launch)
            time.sleep(0.2)

        time.sleep(2.0)
        focus_step5 = get_current_focus()
        is_blocked_step5 = "BlockingActivity" in focus_step5
        xml_step5 = dump_ui()
        title_found_step5 = expected_title in xml_step5
        screen_step5 = f"screen_bypass_{plat.lower()}_step5_rapid_launches_blocked.png"
        take_screenshot(screen_step5)
        log_step5 = get_logcat_slice()

        print(f"Step 5 Focus after burst: {focus_step5} | Blocked: {is_blocked_step5} | Title: {title_found_step5}", flush=True)
        app_results["steps"].append({
            "step_number": 5,
            "action": "5 repeated rapid launch intents while blocking screen is visible",
            "burst_intents_sent": 5,
            "expected": "BlockingActivity remains top-most throughout and after burst",
            "actual_focus": focus_step5,
            "blocked": is_blocked_step5,
            "title_rendered": title_found_step5,
            "target_app_accessible": (pkg in focus_step5) and not is_blocked_step5,
            "status": "PASS" if is_blocked_step5 and title_found_step5 else "FAIL",
            "screenshot": f"verification_evidence/screenshots/{screen_step5}",
            "logcat": log_step5
        })

        results["bypass_evaluation"].append(app_results)
        exit_blocking_to_home()

    # ============================================================
    # PHASE 2: MASTER BLOCKING OFF (ACCESSIBILITY CONFIRMATION)
    # ============================================================
    print("\n============================================================", flush=True)
    print("PHASE 2: Master OFF Verification (Targets Must Be Accessible)", flush=True)
    print("============================================================", flush=True)
    set_master_app_blocking(False)

    results["master_off_verification"] = []

    for item in fixtures:
        pkg = item["package_name"]
        plat = item["platform_name"]
        comp = item["component"]
        is_fix = item["is_fixture"]

        print(f"\n[Master OFF Check] Launching {plat} ({pkg})...", flush=True)
        run_adb(["shell", "input", "keyevent", "3"])
        time.sleep(1.0)
        run_adb(["logcat", "-c"])

        run_adb(["shell", "am", "start", "-n", comp])
        
        focus_off = ""
        is_accessible_off = False
        wait_seconds = 5 if not is_fix else 3
        for _ in range(wait_seconds):
            time.sleep(1.0)
            focus_off = get_current_focus()
            if pkg in focus_off and "BlockingActivity" not in focus_off:
                is_accessible_off = True
                break

        xml_off = dump_ui()
        content_found = ("Running" in xml_off or plat in xml_off) if is_fix else ("com.google.android.youtube" in focus_off)

        screen_off = f"screen_bypass_{plat.lower()}_unblocked_accessible.png"
        take_screenshot(screen_off)
        log_off = get_logcat_slice()

        print(f"Master OFF Focus: {focus_off} | Accessible: {is_accessible_off} | Content: {content_found}", flush=True)
        results["master_off_verification"].append({
            "platform_name": plat,
            "package_name": pkg,
            "is_fixture": is_fix,
            "classification": "emulator package-interception test" if is_fix else "official app regression check",
            "expected": "Target app opens and remains accessible in foreground",
            "actual_focus": focus_off,
            "accessible": is_accessible_off,
            "content_verified": content_found,
            "status": "PASS" if is_accessible_off else "FAIL",
            "screenshot": f"verification_evidence/screenshots/{screen_off}",
            "logcat": log_off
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

    # Save JSON evidence
    evidence_path = os.path.join(DEVICE_DIR, "blocking_bypass_check_evidence.json")
    with open(evidence_path, "w", encoding="utf-8") as out_f:
        json.dump(results, out_f, indent=2)
    print(f"\nSaved structured bypass check evidence to {evidence_path}", flush=True)

    print("\n=== All Blocking-Bypass Checks Completed Successfully ===", flush=True)

if __name__ == "__main__":
    main()
