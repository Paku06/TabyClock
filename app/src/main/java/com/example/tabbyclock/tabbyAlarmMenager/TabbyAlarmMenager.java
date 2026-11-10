package com.example.tabbyclock.tabbyAlarmMenager;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

public class TabbyAlarmMenager {
    public final static String ID_KEY = "id";
    public static void setAlarm(Context context, int id, long timeInMillis) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager == null) {
            Toast.makeText(
                    context,
                    "Nie można uruchomić menedżera alarmów.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !alarmManager.canScheduleExactAlarms()) {

            Toast.makeText(
                    context,
                    "Zezwól aplikacji na ustawianie dokładnych alarmów.",
                    Toast.LENGTH_LONG
            ).show();

            Intent settingsIntent =
                    new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);

            settingsIntent.setData(
                    android.net.Uri.parse("package:" + context.getPackageName())
            );

            settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(settingsIntent);

            return;
        }

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra(ID_KEY, id);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        Log.d("TabbyClock_comment", "ID: " + id);
        Log.d("TabbyClock_comment", "alarm time in millis: " + timeInMillis);
        Log.d("TabbyClock_comment", "current time in millis: " + System.currentTimeMillis());
        Log.d("TabbyClock_comment", "difference in millis: " +
                (timeInMillis - System.currentTimeMillis()));

        alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
        );

        Log.d("TabbyClock_comment", "Alarm planed");
    }

    public static void unSetAlarm(Context context,int id) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, AlarmReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }

        pendingIntent.cancel();
    }
}
