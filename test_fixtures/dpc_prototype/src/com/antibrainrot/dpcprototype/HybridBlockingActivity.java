package com.antibrainrot.dpcprototype;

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
