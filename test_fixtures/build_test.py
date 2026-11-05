import os
import subprocess
import zipfile
import shutil

SDK = r"C:\Users\Hp\AppData\Local\Android\Sdk"
BUILD_TOOLS = os.path.join(SDK, "build-tools", "30.0.3")
AAPT2 = os.path.join(BUILD_TOOLS, "aapt2.exe")
D8_JAR = os.path.join(BUILD_TOOLS, "lib", "d8.jar")
APKSIGNER_JAR = os.path.join(BUILD_TOOLS, "lib", "apksigner.jar")
ANDROID_JAR = os.path.join(SDK, "platforms", "android-33", "android.jar")
JAVA_HOME = r"C:\Program Files\Android\Android Studio\jbr"
JAVA = os.path.join(JAVA_HOME, "bin", "java.exe")
JAVAC = os.path.join(JAVA_HOME, "bin", "javac.exe")
KEYSTORE = os.path.expanduser(r"~\.android\debug.keystore")

def build_fixture(package_name, app_name, out_dir, apk_name, bg_color="#FFFFFF", text_color="#000000"):
    os.makedirs(out_dir, exist_ok=True)
    manifest_path = os.path.join(out_dir, "AndroidManifest.xml")
    manifest_content = f"""<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="{package_name}">
    <uses-sdk android:minSdkVersion="26" android:targetSdkVersion="28" />
    <application android:label="{app_name}">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
"""
    with open(manifest_path, "w", encoding="utf-8") as f:
        f.write(manifest_content)

    src_dir = os.path.join(out_dir, "src", *package_name.split("."))
    os.makedirs(src_dir, exist_ok=True)
    java_file = os.path.join(src_dir, "MainActivity.java")
    java_content = f"""package {package_name};
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {{
    @Override
    protected void onCreate(Bundle savedInstanceState) {{
        super.onCreate(savedInstanceState);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.parseColor("{bg_color}"));
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);

        TextView tv1 = new TextView(this);
        tv1.setText("[EXPOSURE MARKER: {app_name.upper()}]");
        tv1.setTextSize(26);
        tv1.setTextColor(Color.parseColor("{text_color}"));
        tv1.setGravity(Gravity.CENTER);
        layout.addView(tv1);

        TextView tv2 = new TextView(this);
        tv2.setText("DISTINCTIVE TEST FIXTURE CONTENT\\nPACKAGE: {package_name}\\nIF VISIBLE DURING LAUNCH -> EXPOSURE DETECTED");
        tv2.setTextSize(18);
        tv2.setTextColor(Color.parseColor("{text_color}"));
        tv2.setGravity(Gravity.CENTER);
        tv2.setPadding(0, 40, 0, 0);
        layout.addView(tv2);

        setContentView(layout);
    }}
}}
"""
    with open(java_file, "w", encoding="utf-8") as f:
        f.write(java_content)

    # 1. Compile resources with aapt2
    compiled_apk = os.path.join(out_dir, "base.apk")
    res_dir = os.path.join(out_dir, "res")
    os.makedirs(res_dir, exist_ok=True)

    cmd_link = [
        AAPT2, "link",
        "-I", ANDROID_JAR,
        "--manifest", manifest_path,
        "-o", compiled_apk
    ]
    print(f"Linking {package_name}...")
    subprocess.run(cmd_link, check=True)

    # 2. Compile java to class
    classes_dir = os.path.join(out_dir, "classes")
    os.makedirs(classes_dir, exist_ok=True)
    cmd_javac = [
        JAVAC,
        "-source", "1.8",
        "-target", "1.8",
        "-cp", ANDROID_JAR,
        "-d", classes_dir,
        java_file
    ]
    print(f"Compiling java for {package_name}...")
    subprocess.run(cmd_javac, check=True)

    # 3. Compile class to dex with d8
    dex_dir = os.path.join(out_dir, "dex")
    os.makedirs(dex_dir, exist_ok=True)
    class_files = []
    for root, _, files in os.walk(classes_dir):
        for file in files:
            if file.endswith(".class"):
                class_files.append(os.path.join(root, file))

    cmd_d8 = [
        JAVA,
        "-cp", D8_JAR,
        "com.android.tools.r8.D8",
        "--output", dex_dir,
        "--lib", ANDROID_JAR
    ] + class_files
    print(f"Dexing {package_name}...")
    subprocess.run(cmd_d8, check=True)

    # 4. Add classes.dex to compiled_apk
    dex_file = os.path.join(dex_dir, "classes.dex")
    unaligned_apk = os.path.join(out_dir, "unaligned.apk")
    shutil.copyfile(compiled_apk, unaligned_apk)

    with zipfile.ZipFile(unaligned_apk, "a") as zip_ref:
        zip_ref.write(dex_file, "classes.dex")

    # 5. Sign apk
    final_apk = os.path.join(out_dir, apk_name)
    cmd_sign = [
        JAVA,
        "-jar", APKSIGNER_JAR,
        "sign",
        "--ks", KEYSTORE,
        "--ks-pass", "pass:android",
        "--ks-key-alias", "androiddebugkey",
        "--key-pass", "pass:android",
        "--out", final_apk,
        unaligned_apk
    ]
    print(f"Signing {package_name}...")
    subprocess.run(cmd_sign, check=True)
    print(f"Successfully generated {final_apk}")
    return final_apk

if __name__ == "__main__":
    base_dir = r"d:\Documents\GitHub\whatever\brainrot\test_fixtures"
    apks = [
        ("com.instagram.android", "Instagram", "instagram", "instagram-fixture.apk", "#FF00FF", "#000000"), # Bright Magenta
        ("com.facebook.katana", "Facebook", "facebook", "facebook-fixture.apk", "#00FFFF", "#000000"),     # Bright Cyan
        ("com.snapchat.android", "Snapchat", "snapchat", "snapchat-fixture.apk", "#FFFF00", "#000000")     # Bright Yellow
    ]
    for pkg, name, folder, apk, bg, txt in apks:
        build_fixture(pkg, name, os.path.join(base_dir, folder), apk, bg_color=bg, text_color=txt)
