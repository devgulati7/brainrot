package com.antibrainrot.dpcprototype;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

public class DpcCommandActivity extends Activity {
    private static final String TAG = "DpcPrototype";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        String action = intent != null ? intent.getStringExtra("action") : null;
        String targetPackage = intent != null ? intent.getStringExtra("package") : null;

        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(this, DpcReceiver.class);
        boolean isDO = dpm.isDeviceOwnerApp(getPackageName());
        boolean isPO = dpm.isProfileOwnerApp(getPackageName());

        StringBuilder sb = new StringBuilder();
        sb.append("TIMESTAMP: ").append(System.currentTimeMillis()).append("\n");
        sb.append("IS_DEVICE_OWNER: ").append(isDO).append("\n");
        sb.append("IS_PROFILE_OWNER: ").append(isPO).append("\n");
        sb.append("REQUESTED_ACTION: ").append(action).append("\n");
        sb.append("TARGET_PACKAGE: ").append(targetPackage).append("\n");

        if (targetPackage != null && (action != null)) {
            String[] packages = new String[] { targetPackage };
            try {
                if ("suspend".equalsIgnoreCase(action)) {
                    String[] failed = dpm.setPackagesSuspended(admin, packages, true);
                    boolean suspended = dpm.isPackageSuspended(admin, targetPackage);
                    sb.append("OPERATION: suspend\n");
                    sb.append("IS_SUSPENDED: ").append(suspended).append("\n");
                    sb.append("FAILED_COUNT: ").append(failed != null ? failed.length : 0).append("\n");
                    sb.append("FAILED_LIST: ").append(failed != null ? Arrays.toString(failed) : "[]").append("\n");
                } else if ("unsuspend".equalsIgnoreCase(action)) {
                    String[] failed = dpm.setPackagesSuspended(admin, packages, false);
                    boolean suspended = dpm.isPackageSuspended(admin, targetPackage);
                    sb.append("OPERATION: unsuspend\n");
                    sb.append("IS_SUSPENDED: ").append(suspended).append("\n");
                    sb.append("FAILED_COUNT: ").append(failed != null ? failed.length : 0).append("\n");
                    sb.append("FAILED_LIST: ").append(failed != null ? Arrays.toString(failed) : "[]").append("\n");
                } else if ("query".equalsIgnoreCase(action)) {
                    boolean suspended = dpm.isPackageSuspended(admin, targetPackage);
                    sb.append("OPERATION: query\n");
                    sb.append("IS_SUSPENDED: ").append(suspended).append("\n");
                }
            } catch (Exception e) {
                sb.append("EXCEPTION: ").append(e.getClass().getName()).append(": ").append(e.getMessage()).append("\n");
                Log.e(TAG, "Error in action", e);
            }
        }

        String resultStr = sb.toString();
        Log.i(TAG, resultStr);

        // Also write to app cache and /data/local/tmp/dpc_result.txt
        try {
            File outFile = new File("/data/local/tmp/dpc_result.txt");
            FileWriter fw = new FileWriter(outFile);
            fw.write(resultStr);
            fw.close();
            sb.append("OUTPUT_WRITTEN: true\n");
        } catch (IOException e) {
            Log.e(TAG, "Failed writing to /data/local/tmp/dpc_result.txt", e);
            sb.append("OUTPUT_WRITTEN: false (").append(e.getMessage()).append(")\n");
        }

        finish();
    }
}
