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

DPC_DIR = r"d:\Documents\GitHub\whatever\brainrot\test_fixtures\dpc_prototype"

def create_files():
    os.makedirs(os.path.join(DPC_DIR, "res", "xml"), exist_ok=True)
    os.makedirs(os.path.join(DPC_DIR, "src", "com", "antibrainrot", "dpcprototype"), exist_ok=True)

    # 1. Manifest with privileged permission protection & hybrid components
    manifest = """<?xml version="1.0" encoding="utf-8"?>
<!-- TEST-ONLY DPC PROTOTYPE: STRICTLY FOR EXPERIMENTAL VALIDATION. NOT FOR PRODUCTION USE. -->
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.antibrainrot.dpcprototype">
    <uses-sdk android:minSdkVersion="26" android:targetSdkVersion="33" />
    <application android:label="DPC Prototype (Test Only)">
        <receiver
            android:name=".DpcReceiver"
            android:permission="android.permission.BIND_DEVICE_ADMIN"
            android:exported="true">
            <meta-data
                android:name="android.app.device_admin"
                android:resource="@xml/device_admin" />
            <intent-filter>
                <action android:name="android.app.action.DEVICE_ADMIN_ENABLED" />
                <action android:name="android.app.action.PROFILE_PROVISIONING_COMPLETE" />
            </intent-filter>
        </receiver>

        <!-- Protected test-only command interface:
             Requires android.permission.DUMP so third-party apps cannot invoke privileged DPC operations.
             Only ADB shell (UID 2000) or system possesses android.permission.DUMP. -->
        <activity
            android:name=".DpcCommandActivity"
            android:permission="android.permission.DUMP"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
            </intent-filter>
        </activity>

        <!-- Test-only hybrid blocking activity with Open Clean Web Version action -->
        <activity
            android:name=".HybridBlockingActivity"
            android:theme="@android:style/Theme.DeviceDefault.NoActionBar"
            android:exported="true" />

        <!-- Test-only hybrid accessibility service that detects ActionDisabledByAdminDialog -->
        <service
            android:name=".HybridAccessibilityService"
            android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"
            android:exported="true">
            <intent-filter>
                <action android:name="android.accessibilityservice.AccessibilityService" />
            </intent-filter>
            <meta-data
                android:name="android.accessibilityservice"
                android:resource="@xml/accessibility_service_config" />
        </service>
    </application>
</manifest>
"""
    with open(os.path.join(DPC_DIR, "AndroidManifest.xml"), "w", encoding="utf-8") as f:
        f.write(manifest)

    # 2. device_admin.xml
    device_admin = """<device-admin xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-policies>
    </uses-policies>
</device-admin>
"""
    with open(os.path.join(DPC_DIR, "res", "xml", "device_admin.xml"), "w", encoding="utf-8") as f:
        f.write(device_admin)

    # 3. accessibility_service_config.xml
    a11y_config = """<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android"
    android:accessibilityEventTypes="typeWindowStateChanged|typeWindowContentChanged"
    android:accessibilityFeedbackType="feedbackGeneric"
    android:accessibilityFlags="flagDefault|flagRetrieveInteractiveWindows"
    android:canRetrieveWindowContent="true"
    android:notificationTimeout="0" />
"""
    with open(os.path.join(DPC_DIR, "res", "xml", "accessibility_service_config.xml"), "w", encoding="utf-8") as f:
        f.write(a11y_config)

    # 4. DpcReceiver.java
    dpc_receiver = """package com.antibrainrot.dpcprototype;

// TEST-ONLY PROTOTYPE: STRICTLY FOR EXPERIMENTAL VALIDATION. NOT FOR PRODUCTION USE.
import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class DpcReceiver extends DeviceAdminReceiver {
    private static final String TAG = "DpcPrototype";

    @Override
    public void onEnabled(Context context, Intent intent) {
        super.onEnabled(context, intent);
        Log.i(TAG, "DpcReceiver onEnabled: Device Admin / Device Owner active");
    }
}
"""
    with open(os.path.join(DPC_DIR, "src", "com", "antibrainrot", "dpcprototype", "DpcReceiver.java"), "w", encoding="utf-8") as f:
        f.write(dpc_receiver)

    # 5. DpcCommandActivity.java
    dpc_activity = """package com.antibrainrot.dpcprototype;

// TEST-ONLY PROTOTYPE: STRICTLY FOR EXPERIMENTAL VALIDATION. NOT FOR PRODUCTION USE.
import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

public class DpcCommandActivity extends Activity {
    private static final String TAG = "DpcPrototype";
    private static final String TOKEN_PATH = "/data/local/tmp/dpc_auth_token.txt";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        String action = intent != null ? intent.getStringExtra("action") : null;
        String targetPackage = intent != null ? intent.getStringExtra("package") : null;
        String providedToken = intent != null ? intent.getStringExtra("auth_token") : null;

        StringBuilder sb = new StringBuilder();
        sb.append("TIMESTAMP: ").append(System.currentTimeMillis()).append("\\n");

        // Security check: Validate auth token from /data/local/tmp/dpc_auth_token.txt
        String expectedToken = null;
        File tokenFile = new File(TOKEN_PATH);
        if (tokenFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(tokenFile))) {
                expectedToken = br.readLine();
                if (expectedToken != null) {
                    expectedToken = expectedToken.trim();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error reading token file", e);
            }
        }

        if (expectedToken == null || !expectedToken.equals(providedToken)) {
            Log.e(TAG, "AUTHENTICATION_FAILED: Missing or invalid auth_token. Access denied.");
            sb.append("AUTH_STATUS: REJECTED_INVALID_TOKEN\\n");
            emitResult(sb.toString());
            finish();
            return;
        }

        sb.append("AUTH_STATUS: VERIFIED_TOKEN_OK\\n");

        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(this, DpcReceiver.class);
        boolean isDO = dpm.isDeviceOwnerApp(getPackageName());
        boolean isPO = dpm.isProfileOwnerApp(getPackageName());

        sb.append("IS_DEVICE_OWNER: ").append(isDO).append("\\n");
        sb.append("IS_PROFILE_OWNER: ").append(isPO).append("\\n");
        sb.append("REQUESTED_ACTION: ").append(action).append("\\n");
        sb.append("TARGET_PACKAGE: ").append(targetPackage).append("\\n");

        if (targetPackage != null && action != null) {
            String[] packages = new String[] { targetPackage };
            try {
                if ("suspend".equalsIgnoreCase(action)) {
                    String[] failed = dpm.setPackagesSuspended(admin, packages, true);
                    boolean suspended = dpm.isPackageSuspended(admin, targetPackage);
                    sb.append("OPERATION: suspend\\n");
                    sb.append("IS_SUSPENDED: ").append(suspended).append("\\n");
                    sb.append("FAILED_COUNT: ").append(failed != null ? failed.length : 0).append("\\n");
                    sb.append("FAILED_LIST: ").append(failed != null ? Arrays.toString(failed) : "[]").append("\\n");
                } else if ("unsuspend".equalsIgnoreCase(action)) {
                    String[] failed = dpm.setPackagesSuspended(admin, packages, false);
                    boolean suspended = dpm.isPackageSuspended(admin, targetPackage);
                    sb.append("OPERATION: unsuspend\\n");
                    sb.append("IS_SUSPENDED: ").append(suspended).append("\\n");
                    sb.append("FAILED_COUNT: ").append(failed != null ? failed.length : 0).append("\\n");
                    sb.append("FAILED_LIST: ").append(failed != null ? Arrays.toString(failed) : "[]").append("\\n");
                } else if ("hide".equalsIgnoreCase(action)) {
                    boolean hideSuccess = dpm.setApplicationHidden(admin, targetPackage, true);
                    boolean isHidden = dpm.isApplicationHidden(admin, targetPackage);
                    sb.append("OPERATION: hide\\n");
                    sb.append("HIDE_SUCCESS: ").append(hideSuccess).append("\\n");
                    sb.append("IS_HIDDEN: ").append(isHidden).append("\\n");
                } else if ("unhide".equalsIgnoreCase(action)) {
                    boolean unhideSuccess = dpm.setApplicationHidden(admin, targetPackage, false);
                    boolean isHidden = dpm.isApplicationHidden(admin, targetPackage);
                    sb.append("OPERATION: unhide\\n");
                    sb.append("UNHIDE_SUCCESS: ").append(unhideSuccess).append("\\n");
                    sb.append("IS_HIDDEN: ").append(isHidden).append("\\n");
                } else if ("query".equalsIgnoreCase(action)) {
                    boolean suspended = false;
                    try {
                        suspended = dpm.isPackageSuspended(admin, targetPackage);
                    } catch (Exception ignored) {}
                    boolean isHidden = dpm.isApplicationHidden(admin, targetPackage);
                    sb.append("OPERATION: query\\n");
                    sb.append("IS_SUSPENDED: ").append(suspended).append("\\n");
                    sb.append("IS_HIDDEN: ").append(isHidden).append("\\n");
                }
            } catch (Exception e) {
                sb.append("EXCEPTION: ").append(e.getClass().getName()).append(": ").append(e.getMessage()).append("\\n");
                Log.e(TAG, "Error in action", e);
            }
        }

        emitResult(sb.toString());
        finish();
    }

    private void emitResult(String resultStr) {
        Log.i(TAG, "[DPC_RESULT_START]\\n" + resultStr + "[DPC_RESULT_END]");

        try {
            File externalDir = getExternalFilesDir(null);
            if (externalDir != null) {
                File outFile = new File(externalDir, "dpc_result.txt");
                FileWriter fw = new FileWriter(outFile);
                fw.write(resultStr);
                fw.close();
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed writing to externalFilesDir", e);
        }
    }
}
"""
    with open(os.path.join(DPC_DIR, "src", "com", "antibrainrot", "dpcprototype", "DpcCommandActivity.java"), "w", encoding="utf-8") as f:
        f.write(dpc_activity)

    # 6. HybridAccessibilityService.java
    hybrid_a11y = """package com.antibrainrot.dpcprototype;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;

public class HybridAccessibilityService extends AccessibilityService {
    private static final String TAG = "HybridA11y";
    private long lastTriggerTime = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        int eventType = event.getEventType();
        if (eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            return;
        }

        CharSequence pkgName = event.getPackageName();
        CharSequence className = event.getClassName();

        boolean isSettings = pkgName != null && pkgName.toString().contains("settings");
        boolean isAdminDialog = false;

        if (className != null && className.toString().contains("ActionDisabledByAdminDialog")) {
            isAdminDialog = true;
        }

        if (isSettings && !isAdminDialog) {
            List<CharSequence> texts = event.getText();
            if (texts != null) {
                for (CharSequence text : texts) {
                    if (text != null) {
                        String t = text.toString().toLowerCase();
                        if (t.contains("disabled by admin") || t.contains("can't open app") || t.contains("action disabled")) {
                            isAdminDialog = true;
                            break;
                        }
                    }
                }
            }
        }

        if (isSettings && !isAdminDialog) {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root != null) {
                List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText("disabled");
                if (nodes != null && !nodes.isEmpty()) {
                    isAdminDialog = true;
                }
            }
        }

        if (isAdminDialog) {
            long now = System.currentTimeMillis();
            if (now - lastTriggerTime < 1500) {
                return; // Debounce rapid triggers
            }
            lastTriggerTime = now;
            Log.i(TAG, "ActionDisabledByAdminDialog DETECTED! Launching HybridBlockingActivity...");

            Intent intent = new Intent(this, HybridBlockingActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
            intent.putExtra("target_package", "com.instagram.android");
            startActivity(intent);
        }
    }

    @Override
    public void onInterrupt() {
        Log.i(TAG, "HybridAccessibilityService interrupted");
    }
}
"""
    with open(os.path.join(DPC_DIR, "src", "com", "antibrainrot", "dpcprototype", "HybridAccessibilityService.java"), "w", encoding="utf-8") as f:
        f.write(hybrid_a11y)

    # 7. HybridBlockingActivity.java
    hybrid_blocking = """package com.antibrainrot.dpcprototype;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class HybridBlockingActivity extends Activity {
    private static final String TAG = "HybridBlocking";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final String targetPkg = getIntent() != null ? getIntent().getStringExtra("target_package") : "com.instagram.android";
        Log.i(TAG, "HybridBlockingActivity displayed for: " + targetPkg);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(0xFF1E1E2C);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("Instagram Blocked (Mindful Pause)");
        title.setTextSize(22);
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Anti-Brainrot Hybrid Shield Active\\nTake a deep breath before opening clean web.");
        subtitle.setTextSize(16);
        subtitle.setTextColor(0xFFCCCCCC);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 24, 0, 48);
        layout.addView(subtitle);

        final TextView status = new TextView(this);
        status.setText("Status: Redirection Shield In Front");
        status.setTextSize(14);
        status.setTextColor(0xFF4AE290);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 0, 0, 36);
        layout.addView(status);

        Button btnCleanWeb = new Button(this);
        btnCleanWeb.setText("Open Clean Web Version");
        btnCleanWeb.setBackgroundColor(0xFF4A90E2);
        btnCleanWeb.setTextColor(0xFFFFFFFF);
        btnCleanWeb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i(TAG, "Open Clean Web Version clicked for " + targetPkg);
                status.setText("Redirecting to Clean Web: https://www.instagram.com");
            }
        });
        layout.addView(btnCleanWeb);

        Button btnReturnHome = new Button(this);
        btnReturnHome.setText("Return to Home");
        btnReturnHome.setBackgroundColor(0xFF333344);
        btnReturnHome.setTextColor(0xFFFFFFFF);
        btnReturnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i(TAG, "Return to Home clicked");
                Intent homeIntent = new Intent(Intent.ACTION_MAIN);
                homeIntent.addCategory(Intent.CATEGORY_HOME);
                homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(homeIntent);
                finishAndRemoveTask();
            }
        });
        layout.addView(btnReturnHome);

        setContentView(layout);
    }

    @Override
    public void onBackPressed() {
        Log.i(TAG, "Back pressed in HybridBlockingActivity");
        Intent homeIntent = new Intent(Intent.ACTION_MAIN);
        homeIntent.addCategory(Intent.CATEGORY_HOME);
        homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(homeIntent);
        finishAndRemoveTask();
    }
}
"""
    with open(os.path.join(DPC_DIR, "src", "com", "antibrainrot", "dpcprototype", "HybridBlockingActivity.java"), "w", encoding="utf-8") as f:
        f.write(hybrid_blocking)

def build():
    create_files()
    out_dir = DPC_DIR
    res_dir = os.path.join(out_dir, "res")
    manifest_path = os.path.join(out_dir, "AndroidManifest.xml")

    # 1. Compile resources
    compiled_res_zip = os.path.join(out_dir, "compiled_res.zip")
    cmd_compile_res = [
        AAPT2, "compile",
        "--dir", res_dir,
        "-o", compiled_res_zip
    ]
    print("Compiling resources...")
    subprocess.run(cmd_compile_res, check=True)

    # 2. Link resources
    base_apk = os.path.join(out_dir, "base.apk")
    cmd_link = [
        AAPT2, "link",
        "-I", ANDROID_JAR,
        "--manifest", manifest_path,
        "-o", base_apk,
        compiled_res_zip
    ]
    print("Linking...")
    subprocess.run(cmd_link, check=True)

    # 3. Compile Java classes
    classes_dir = os.path.join(out_dir, "classes")
    if os.path.exists(classes_dir):
        shutil.rmtree(classes_dir)
    os.makedirs(classes_dir, exist_ok=True)

    java_files = [
        os.path.join(out_dir, "src", "com", "antibrainrot", "dpcprototype", "DpcReceiver.java"),
        os.path.join(out_dir, "src", "com", "antibrainrot", "dpcprototype", "DpcCommandActivity.java"),
        os.path.join(out_dir, "src", "com", "antibrainrot", "dpcprototype", "HybridAccessibilityService.java"),
        os.path.join(out_dir, "src", "com", "antibrainrot", "dpcprototype", "HybridBlockingActivity.java")
    ]
    cmd_javac = [
        JAVAC,
        "-source", "1.8",
        "-target", "1.8",
        "-cp", ANDROID_JAR,
        "-d", classes_dir
    ] + java_files
    print("Compiling Java...")
    subprocess.run(cmd_javac, check=True)

    # 4. Dex with d8
    dex_dir = os.path.join(out_dir, "dex")
    if os.path.exists(dex_dir):
        shutil.rmtree(dex_dir)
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
    print("Dexing...")
    subprocess.run(cmd_d8, check=True)

    # 5. Add classes.dex to base.apk
    dex_file = os.path.join(dex_dir, "classes.dex")
    unaligned_apk = os.path.join(out_dir, "unaligned.apk")
    shutil.copyfile(base_apk, unaligned_apk)
    with zipfile.ZipFile(unaligned_apk, "a") as zip_ref:
        zip_ref.write(dex_file, "classes.dex")

    # 6. Sign APK
    final_apk = os.path.join(out_dir, "dpc_prototype.apk")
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
    print("Signing APK...")
    subprocess.run(cmd_sign, check=True)

    # Clean intermediate build files
    for p in [classes_dir, dex_dir, compiled_res_zip, base_apk, unaligned_apk, final_apk + ".idsig"]:
        if os.path.isdir(p):
            shutil.rmtree(p)
        elif os.path.isfile(p):
            os.remove(p)

    print(f"Successfully generated {final_apk}")

if __name__ == "__main__":
    build()
