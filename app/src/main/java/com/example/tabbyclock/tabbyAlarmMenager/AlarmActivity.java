package com.example.tabbyclock.tabbyAlarmMenager;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AlarmActivity extends Activity {
    private final String MESSAGE = "Czas wstać!";
    private final String STOP_TEXT = "WYŁĄCZ BUDZIK";
    private final String TITLE_TEXT = "⏰ ALARM!";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                            | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            );
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(40, 40, 40, 40);

        TextView title = new TextView(this);
        title.setText(TITLE_TEXT);
        title.setTextSize(36);
        title.setGravity(Gravity.CENTER);

        TextView message = new TextView(this);
        message.setText(MESSAGE);
        message.setTextSize(24);
        message.setGravity(Gravity.CENTER);

        Button stopButton = new Button(this);
        stopButton.setText(STOP_TEXT);

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        buttonParams.setMargins(0, 40, 0, 0);

        layout.addView(title);
        layout.addView(message);
        layout.addView(stopButton, buttonParams);

        setContentView(layout);

        stopButton.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(
                    AlarmActivity.this,
                    AlarmService.class
            );

            stopService(serviceIntent);
            finish();
        });
    }
}