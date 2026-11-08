package com.antibrainrot.dpcprototype;

// TEST-ONLY PROTOTYPE: STRICTLY FOR EXPERIMENTAL VALIDATION. NOT FOR PRODUCTION USE.
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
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
        sb.append("TIMESTAMP: ").append(System.currentTimeMillis()).append("\n");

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
            sb.append("AUTH_STATUS: REJECTED_INVALID_TOKEN\n");
            emitResult(sb.toString());
            finish();
            return;
        }

        sb.append("AUTH_STATUS: VERIFIED_TOKEN_OK\n");

        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(this, DpcReceiver.class);
        boolean isDO = dpm.isDeviceOwnerApp(getPackageName());
        boolean isPO = dpm.isProfileOwnerApp(getPackageName());

        sb.append("IS_DEVICE_OWNER: ").append(isDO).append("\n");
        sb.append("IS_PROFILE_OWNER: ").append(isPO).append("\n");
        sb.append("REQUESTED_ACTION: ").append(action).append("\n");
        sb.append("TARGET_PACKAGE: ").append(targetPackage).append("\n");

        if (targetPackage != null && action != null) {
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
                } else if ("hide".equalsIgnoreCase(action)) {
                    boolean hideSuccess = dpm.setApplicationHidden(admin, targetPackage, true);
                    boolean isHidden = dpm.isApplicationHidden(admin, targetPackage);
                    sb.append("OPERATION: hide\n");
                    sb.append("HIDE_SUCCESS: ").append(hideSuccess).append("\n");
                    sb.append("IS_HIDDEN: ").append(isHidden).append("\n");
                } else if ("unhide".equalsIgnoreCase(action)) {
                    boolean unhideSuccess = dpm.setApplicationHidden(admin, targetPackage, false);
                    boolean isHidden = dpm.isApplicationHidden(admin, targetPackage);
                    sb.append("OPERATION: unhide\n");
                    sb.append("UNHIDE_SUCCESS: ").append(unhideSuccess).append("\n");
                    sb.append("IS_HIDDEN: ").append(isHidden).append("\n");
                } else if ("query".equalsIgnoreCase(action)) {
                    boolean suspended = false;
                    try {
                        suspended = dpm.isPackageSuspended(admin, targetPackage);
                    } catch (Exception ignored) {}
                    boolean isHidden = dpm.isApplicationHidden(admin, targetPackage);
                    sb.append("OPERATION: query\n");
                    sb.append("IS_SUSPENDED: ").append(suspended).append("\n");
                    sb.append("IS_HIDDEN: ").append(isHidden).append("\n");
                } else if ("post_notification".equalsIgnoreCase(action)) {
                    NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                    String channelId = "test_hybrid_channel";
                    NotificationChannel channel = new NotificationChannel(channelId, "Test Notifications", NotificationManager.IMPORTANCE_HIGH);
                    nm.createNotificationChannel(channel);

                    Intent targetIntent = new Intent();
                    targetIntent.setComponent(new ComponentName(targetPackage, "com.instagram.android.MainActivity"));
                    targetIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    PendingIntent pi = PendingIntent.getActivity(this, 101, targetIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                    Notification notification = new Notification.Builder(this, channelId)
                        .setContentTitle("Instagram Test Notification")
                        .setContentText("Tap to open suspended Instagram")
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentIntent(pi)
                        .setAutoCancel(true)
                        .build();
                    nm.notify(1001, notification);
                    sb.append("OPERATION: post_notification\n");
                    sb.append("NOTIFICATION_POSTED: true\n");
                } else if ("trigger_caller_launch".equalsIgnoreCase(action)) {
                    Intent targetIntent = new Intent();
                    targetIntent.setComponent(new ComponentName(targetPackage, "com.instagram.android.MainActivity"));
                    targetIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(targetIntent);
                    sb.append("OPERATION: trigger_caller_launch\n");
                    sb.append("CALLER_LAUNCH_TRIGGERED: true\n");
                }
            } catch (Exception e) {
                sb.append("EXCEPTION: ").append(e.getClass().getName()).append(": ").append(e.getMessage()).append("\n");
                Log.e(TAG, "Error in action", e);
            }
        }

        emitResult(sb.toString());
        finish();
    }

    private void emitResult(String resultStr) {
        Log.i(TAG, "[DPC_RESULT_START]\n" + resultStr + "[DPC_RESULT_END]");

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
