package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.example.tabbyclock.main.MainActivity;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("TabbyClock_comment", "receiverStart");

        int alarmId = intent.getIntExtra(TabbyAlarmMenager.ID_KEY, -1);


        if(AlarmList.getList() == null) {
            AlarmList.init(context);
        }
        AlarmList.alarmActive(alarmId, context);

        Intent serviceIntent = new Intent(context, AlarmService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }
}