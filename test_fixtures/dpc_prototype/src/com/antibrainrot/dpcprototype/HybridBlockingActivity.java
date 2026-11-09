package com.antibrainrot.dpcprototype;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class HybridBlockingActivity extends Activity {
    private static final String TAG = "HybridBlocking";
    private long dialogDetectedElapsedMs = 0;
    private long activityOnCreateMs = 0;
    private long preDrawMs = 0;
    private long focusGainedMs = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activityOnCreateMs = SystemClock.elapsedRealtime();

        Intent incoming = getIntent();
        final String targetPkg = incoming != null ? incoming.getStringExtra("target_package") : "com.instagram.android";
        dialogDetectedElapsedMs = incoming != null ? incoming.getLongExtra("dialog_detected_elapsed_ms", 0) : 0;
        long onCreateDeltaMs = dialogDetectedElapsedMs > 0 ? (activityOnCreateMs - dialogDetectedElapsedMs) : -1;

        Log.i("HYBRID_TIMING", "BLOCKER_ON_CREATE: elapsedRealtimeMs=" + activityOnCreateMs + " (deltaFromDetectionMs=" + onCreateDeltaMs + ")");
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
        subtitle.setText("Anti-Brainrot Hybrid Shield Active\nTake a deep breath before opening clean web.");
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
                Intent browserIntent = new Intent();
                browserIntent.setComponent(new ComponentName("com.antibrainrot.app", "com.antibrainrot.app.MainActivity"));
                browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                browserIntent.putExtra("extra_open_platform", "instagram");
                try {
                    startActivity(browserIntent);
                    Log.i(TAG, "Launched production filtered browser for instagram via MainActivity");
                    status.setText("Launched Production Filtered Browser: com.antibrainrot.app");
                } catch (Exception e) {
                    Log.e(TAG, "Failed to launch production filtered browser", e);
                    status.setText("Production Browser Launch Failed: " + e.getMessage());
                }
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

        layout.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            private boolean preDrawReported = false;
            @Override
            public boolean onPreDraw() {
                if (!preDrawReported) {
                    preDrawReported = true;
                    preDrawMs = SystemClock.elapsedRealtime();
                    long preDrawLatencyMs = dialogDetectedElapsedMs > 0 ? (preDrawMs - dialogDetectedElapsedMs) : -1;
                    Log.i("HYBRID_TIMING", "BLOCKER_PRE_DRAW_CALLBACK: elapsedRealtimeMs=" + preDrawMs + " preDrawLatencyMs=" + preDrawLatencyMs);
                    saveTiming();
                }
                return true;
            }
        });
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            focusGainedMs = SystemClock.elapsedRealtime();
            long focusLatencyMs = dialogDetectedElapsedMs > 0 ? (focusGainedMs - dialogDetectedElapsedMs) : -1;
            Log.i("HYBRID_TIMING", "BLOCKER_FOCUS_GAINED: elapsedRealtimeMs=" + focusGainedMs + " focusTransitionLatencyMs=" + focusLatencyMs);
            saveTiming();
        }
    }

    private synchronized void saveTiming() {
        try {
            File externalDir = getExternalFilesDir(null);
            if (externalDir != null) {
                File timingFile = new File(externalDir, "hybrid_timing.txt");
                FileWriter fw = new FileWriter(timingFile);
                fw.write("DIALOG_DETECTED_MS: " + dialogDetectedElapsedMs + "\n");
                fw.write("ACTIVITY_ON_CREATE_MS: " + activityOnCreateMs + "\n");
                fw.write("PRE_DRAW_MS: " + preDrawMs + "\n");
                fw.write("FOCUS_GAINED_MS: " + focusGainedMs + "\n");
                long onCreateLatency = (activityOnCreateMs > 0 && dialogDetectedElapsedMs > 0) ? (activityOnCreateMs - dialogDetectedElapsedMs) : -1;
                long preDrawLatency = (preDrawMs > 0 && dialogDetectedElapsedMs > 0) ? (preDrawMs - dialogDetectedElapsedMs) : -1;
                long focusLatency = (focusGainedMs > 0 && dialogDetectedElapsedMs > 0) ? (focusGainedMs - dialogDetectedElapsedMs) : -1;
                fw.write("ON_CREATE_LATENCY_MS: " + onCreateLatency + "\n");
                fw.write("PRE_DRAW_LATENCY_MS: " + preDrawLatency + "\n");
                fw.write("FOCUS_LATENCY_MS: " + focusLatency + "\n");
                // Compatibility aliases
                fw.write("FIRST_DRAW_MS: " + preDrawMs + "\n");
                fw.write("DRAW_LATENCY_MS: " + preDrawLatency + "\n");
                fw.close();
            }
        } catch (IOException e) {
            Log.e(TAG, "Error writing timing file", e);
        }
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