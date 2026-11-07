package com.example.tabbyclock.Windows;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.tabbyclock.R;
import com.example.tabbyclock.main.MainActivity;
import com.example.tabbyclock.tabbyAlarmMenager.Alarm;

public class AlarmItem extends LinearLayout {
    private Alarm alarm;
    private Switch alarmSwitch;

    public AlarmItem(Context context, Alarm alarm) {
        super(context);
        this.alarm = alarm;

        LayoutInflater.from(context).inflate(
                R.layout.alarm_item,
                this,
                true
        );

        init();
    }

    private void init(){
        TextView alarmTime = findViewById(R.id.alarmTime);
        TextView alarmDescription = findViewById(R.id.alarmDescription);

        int hour;
        int minute;

        if(alarm.isSingle()){
            hour = alarm.getHour();
            minute = alarm.getMinute();
        }
        else{
            hour = alarm.getNextAlarmHour();
            minute = alarm.getNextAlarmMinute();
        }

        String time = String.format("%02d:%02d", hour, minute);

        alarmTime.setText(time);
        alarmDescription.setText(String.format("Alarm_%d",alarm.getNextAlarmId()));

        alarmSwitch = findViewById(R.id.alarmSwitch);
        alarmSwitch.setChecked(alarm.isEnabled());
        alarmSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                MainActivity.mainActivity.getAlarmList().setAlarm(alarm);
            } else {
                MainActivity.mainActivity.getAlarmList().unSetAlarm(alarm);
            }

        });

        ImageButton deleteAlam = findViewById(R.id.deleteAlarm);
        deleteAlam.setOnClickListener(v -> {
            MainActivity.mainActivity.getAlarmList().removeAlarm(alarm);
            MainActivity.mainActivity.getAlarmContainer().removeView(this);
        });
    }

    public void setAlarmSwitch() {
        alarmSwitch.setChecked(alarm.isEnabled());
    }
}
