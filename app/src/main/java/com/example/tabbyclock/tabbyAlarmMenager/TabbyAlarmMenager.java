package com.example.tabbyclock.tabbyAlarmMenager;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import com.example.tabbyclock.main.MainActivity;
import com.example.tabbyclock.time.Time;

public class TabbyAlarmMenager {
    public static void setAlarm(int id,long timeInMillis) {
        AlarmManager alarmManager =
                (AlarmManager) MainActivity.mainActivity.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager == null) {
            Toast.makeText(
                    MainActivity.mainActivity,
                    "Nie można uruchomić menedżera alarmów.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !alarmManager.canScheduleExactAlarms()) {

            Toast.makeText(
                    MainActivity.mainActivity,
                    "Zezwól aplikacji na ustawianie dokładnych alarmów.",
                    Toast.LENGTH_LONG
            ).show();

            Intent settingsIntent =
                    new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);

            settingsIntent.setData(
                    android.net.Uri.parse("package:" + MainActivity.mainActivity.getPackageName())
            );

            settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            MainActivity.mainActivity.startActivity(settingsIntent);

            return;
        }

        Intent intent = new Intent(MainActivity.mainActivity, AlarmReceiver.class);
        intent.putExtra("alarmId", id);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                MainActivity.mainActivity,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );


        alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
        );


        Toast.makeText(
                MainActivity.mainActivity,
                String.format(
                        java.util.Locale.getDefault(),
                        "Budzik zadzwoni za " + Time.getTimeUntilAlarmFormatted(timeInMillis)
                ),
                Toast.LENGTH_LONG
        ).show();


    }

    public static void unSetAlarm(int id) {
        AlarmManager alarmManager =
                (AlarmManager) MainActivity.mainActivity.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(MainActivity.mainActivity, AlarmReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                MainActivity.mainActivity,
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
