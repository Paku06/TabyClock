package com.example.tabbyclock.gui;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import com.example.tabbyclock.R;
import com.example.tabbyclock.main.MainActivity;
import com.example.tabbyclock.tabbyAlarmMenager.Alarm;
import com.example.tabbyclock.tabbyAlarmMenager.AlarmList;
import com.example.tabbyclock.time.Time;
import com.example.tabbyclock.time.Updatable;
import com.example.tabbyclock.time.Updater;

public class AlarmItem extends LinearLayout implements Updatable {
    private Alarm alarm;
    private Switch alarmSwitch;
    private TextView alarmDescription;
    private TextView alarmTime;
    private TextView alarmName;
    private Context context;
    public AlarmItem(Context context, Alarm alarm, AlarmContainer alarmContainer) {
        super(context);
        this.context = context;
        this.alarm = alarm;

        Log.d("TabbyClock_comment", "start");
        LayoutInflater.from(context).inflate(
                R.layout.alarm_item,
                this,
                true
        );

        Log.d("TabbyClock_comment", "init start");
        init(alarmContainer);
        Log.d("TabbyClock_comment", "init finished");

        Updater.add(this);
        Log.d("TabbyClock_comment", "Updater.add finished");

        update();
        Log.d("TabbyClock_comment", "update finished");
    }

    @Override
    public void update(){
        long timeinMillis = alarm.getNextAlarm();

        if (timeinMillis == 0){
            setAlarmDescription("alarm wyłączony");
        }
        else {
            setAlarmDescription(Time.getTimeUntilAlarmFormatted(timeinMillis));
        }

        setAlarmName(alarm.getNextAlarmId());

        setAlarmTime(alarm.getHour(),alarm.getMinute());
        setAlarmSwitch();
    }
    private void setAlarmName(int id){
        alarmName.setText(String.format("alarm_id:%d",id));
    }
    public void setAlarmDescription(String text) {
        alarmDescription.setText(text);
    }

    public void setAlarmTime(int hour, int minute){
        alarmTime.setText(String.format("%02d:%02d", hour, minute));
    }
    private void init(AlarmContainer alarmContainer){
        alarmTime = findViewById(R.id.alarmTime);
        alarmDescription = findViewById(R.id.alarmDescription);
        alarmName = findViewById(R.id.alarmName);

        alarmSwitch = findViewById(R.id.alarmSwitch);
        alarmSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AlarmList.setAlarm(alarm);
            } else {
                AlarmList.unSetAlarm(alarm);
            }
        });

        ImageButton deleteAlam = findViewById(R.id.deleteAlarm);
        deleteAlam.setOnClickListener(v -> {
            AlarmList.removeAlarm(alarm);
            alarmContainer.removeAlarmFromContainer(this);
        });

    }

    public void setAlarmSwitch() {
        if (alarmSwitch.isChecked() != alarm.isEnabled()) {
            alarmSwitch.setOnCheckedChangeListener(null);
            alarmSwitch.setChecked(alarm.isEnabled());

            alarmSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    AlarmList.setAlarm(alarm);
                } else {
                    AlarmList.unSetAlarm(alarm);
                }
            });
        }
    }
}
