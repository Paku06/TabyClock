package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.tabbyclock.main.MainActivity;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        Intent serviceIntent = new Intent(context, AlarmService.class);

        int alarmId = intent.getIntExtra("alarmId", -1);

        MainActivity.mainActivity.getAlarmList().alarmActive(alarmId);

        context.startForegroundService(serviceIntent);
    }
}