package com.instagram.android;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.parseColor("#FF00FF"));
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);

        TextView tv1 = new TextView(this);
        tv1.setText("[EXPOSURE MARKER: INSTAGRAM]");
        tv1.setTextSize(26);
        tv1.setTextColor(Color.parseColor("#000000"));
        tv1.setGravity(Gravity.CENTER);
        layout.addView(tv1);

        TextView tv2 = new TextView(this);
        tv2.setText("DISTINCTIVE TEST FIXTURE CONTENT\nPACKAGE: com.instagram.android\nIF VISIBLE DURING LAUNCH -> EXPOSURE DETECTED");
        tv2.setTextSize(18);
        tv2.setTextColor(Color.parseColor("#000000"));
        tv2.setGravity(Gravity.CENTER);
        tv2.setPadding(0, 40, 0, 0);
        layout.addView(tv2);

        setContentView(layout);
    }
}
