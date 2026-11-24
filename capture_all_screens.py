import subprocess
import time
import xml.etree.ElementTree as ET
import re
import os
import sys

ADB = r"C:\Users\Hp\AppData\Local\Android\Sdk\platform-tools\adb.exe"
DEVICE_SERIAL = "P2228J001966"
OUT_DIR = r"D:\Documents\GitHub\whatever\brainrot\verification_evidence\screenshots"

def adb_shell(cmd_list):
    full_cmd = [ADB, "-s", DEVICE_SERIAL, "shell"] + cmd_list
    res = subprocess.run(full_cmd, capture_output=True, text=True)
    return res.stdout.strip()

def capture_screen(filename):
    os.makedirs(OUT_DIR, exist_ok=True)
    local_path = os.path.join(OUT_DIR, filename)
    remote_path = f"/sdcard/{filename}"
    adb_shell(["screencap", "-p", remote_path])
    subprocess.run([ADB, "-s", DEVICE_SERIAL, "pull", remote_path, local_path], check=True, capture_output=True)
    adb_shell(["rm", "-f", remote_path])
    sz = os.path.getsize(local_path)
    print(f"Captured {filename} ({sz:,} bytes) -> {local_path}")
    return local_path

def dump_ui(filename="ui_temp.xml"):
    adb_shell(["uiautomator", "dump", "/sdcard/ui_temp.xml"])
    subprocess.run([ADB, "-s", DEVICE_SERIAL, "pull", "/sdcard/ui_temp.xml", filename], capture_output=True)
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

def tap_node(tree, text_predicate, desc="node"):
    node = find_node(tree, text_predicate)
    if not node:
        raise RuntimeError(f"Could not find {desc} on screen!")
    cx, cy, bounds, label = node
    print(f"Tapping {label} at ({cx}, {cy})...")
    adb_shell(["input", "tap", str(cx), str(cy)])
    time.sleep(2.0)

def main():
    print("=== Capturing All 8 Fresh UI Screenshots on Physical Nothing Phone (1) ===")
    
    # 0. Wake and unlock
    adb_shell(["input", "keyevent", "224"])
    adb_shell(["wm", "dismiss-keyguard"])

    # Ensure accessibility enabled
    adb_shell(["settings", "put", "secure", "enabled_accessibility_services", "com.antibrainrot.app/com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService"])
    adb_shell(["settings", "put", "secure", "accessibility_enabled", "1"])
    time.sleep(1.0)

    # 1. Dashboard Screen
    print("\n--- 1. Dashboard Screen ---")
    adb_shell(["am", "force-stop", "com.antibrainrot.app"])
    adb_shell(["am", "start", "-n", "com.antibrainrot.app/.MainActivity"])
    time.sleep(2.5)
    capture_screen("dashboard.png")

    # 2. Statistics Screen
    print("\n--- 2. Statistics Screen ---")
    tree = dump_ui()
    tap_node(tree, lambda t: "usage statistics" in t.lower() or "bar chart" in t.lower(), "Usage Statistics icon")
    time.sleep(2.0)
    capture_screen("statistics.png")

    # 3. Settings Screen
    print("\n--- 3. Settings Screen ---")
    # Return to dashboard then open settings
    adb_shell(["input", "keyevent", "4"]) # back
    time.sleep(1.5)
    tree = dump_ui()
    tap_node(tree, lambda t: "settings" in t.lower(), "Settings icon")
    time.sleep(2.0)
    capture_screen("settings.png")

    # 4. Focus Screen
    print("\n--- 4. Focus Screen ---")
    adb_shell(["input", "keyevent", "4"]) # back to dashboard
    time.sleep(1.5)
    tree = dump_ui()
    tap_node(tree, lambda t: "focus mode" in t.lower(), "Focus Mode card")
    time.sleep(2.0)
    capture_screen("focus.png")

    # 5. Permissions Screen
    print("\n--- 5. Permissions Screen ---")
    adb_shell(["input", "keyevent", "4"]) # back to dashboard
    time.sleep(1.5)
    tree = dump_ui()
    # Find setup needed pill or permissions review
    perm_node = find_node(tree, lambda t: "setup needed" in t.lower() or "permissions" in t.lower() or "review" in t.lower())
    if perm_node:
        tap_node(tree, lambda t: "setup needed" in t.lower() or "permissions" in t.lower() or "review" in t.lower(), "Permissions entry")
    else:
        # Open via Settings -> Guided Permissions Setup
        tap_node(tree, lambda t: "settings" in t.lower(), "Settings icon")
        time.sleep(1.5)
        tree_s = dump_ui()
        tap_node(tree_s, lambda t: "setup" in t.lower() or "permission" in t.lower(), "Permissions Setup row")
    time.sleep(2.0)
    capture_screen("permissions.png")

    # 6. Browser Screen
    print("\n--- 6. Filtered Browser Screen ---")
    adb_shell(["am", "start", "-n", "com.antibrainrot.app/.MainActivity",
               "--es", "extra_open_platform", "youtube"])
    time.sleep(4.0)
    capture_screen("browser.png")

    # 7. Native Instagram Block Screen
    print("\n--- 7. Native Instagram Block Screen ---")
    adb_shell(["am", "force-stop", "com.instagram.android"])
    adb_shell(["input", "keyevent", "3"]) # home
    time.sleep(1.0)
    adb_shell(["am", "start", "-n", "com.instagram.android/com.instagram.android.activity.MainTabActivity"])
    time.sleep(3.0)
    capture_screen("native_instagram_blocked.png")

    # 8. In-App Reel Block Screen
    print("\n--- 8. In-App Reel Block Screen ---")
    adb_shell(["input", "keyevent", "3"]) # home
    time.sleep(1.0)
    adb_shell(["am", "start", "-n", "com.antibrainrot.app/.MainActivity",
               "--es", "extra_open_platform", "instagram",
               "--es", "extra_open_url", "https://www.instagram.com/reel/DfhCob9NQ6F/"])
    time.sleep(4.5)
    # Upward swipe to advance to next reel
    print("Swiping up to advance to next Reel...")
    adb_shell(["input", "swipe", "540", "1600", "540", "600", "250"])
    time.sleep(2.5)
    capture_screen("reel_blocked.png")

    print("\n=== All 8 Screenshots Captured Successfully! ===")

if __name__ == "__main__":
    main()
