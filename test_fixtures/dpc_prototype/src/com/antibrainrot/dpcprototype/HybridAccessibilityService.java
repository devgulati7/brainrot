package com.antibrainrot.dpcprototype;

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
            long dialogDetectedElapsedMs = android.os.SystemClock.elapsedRealtime();
            long dialogDetectedWallMs = System.currentTimeMillis();
            Log.i("HYBRID_TIMING", "ACTION_DISABLED_DIALOG_DETECTED: elapsedRealtimeMs=" + dialogDetectedElapsedMs + " wallMs=" + dialogDetectedWallMs);
            Log.i(TAG, "ActionDisabledByAdminDialog DETECTED at " + dialogDetectedElapsedMs + " ms. Launching HybridBlockingActivity...");

            Intent intent = new Intent(this, HybridBlockingActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
            intent.putExtra("target_package", "com.instagram.android");
            intent.putExtra("dialog_detected_elapsed_ms", dialogDetectedElapsedMs);
            intent.putExtra("dialog_detected_wall_ms", dialogDetectedWallMs);
            startActivity(intent);
        }
    }

    @Override
    public void onInterrupt() {
        Log.i(TAG, "HybridAccessibilityService interrupted");
    }
}
