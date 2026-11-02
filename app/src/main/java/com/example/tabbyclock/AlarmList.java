package com.example.tabbyclock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;

public class AlarmList implements Iterable<AlarmData>{
    private ArrayList<AlarmData> alarmList;
    private Context context;
    AlarmList(Context context){
        alarmList = AlarmStorage.loadAlarms(context);
        this.context = context;
    }

    public AlarmData get(int index){
        return alarmList.get(index);
    }
    public void setAlarm(AlarmData alarm) {
        if(isIdAllowed(alarm.id)){
            return;
        }
        alarm.enabled = true;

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

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, alarm.hour);
        calendar.set(Calendar.MINUTE, alarm.minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // Jeśli wybrana godzina już minęła, ustaw alarm na jutro.
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        Intent intent = new Intent(context, AlarmReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                pendingIntent
        );

        Toast.makeText(
                context,
                String.format(
                        java.util.Locale.getDefault(),
                        "Budzik ustawiony na %02d:%02d",
                        alarm.hour,
                        alarm.minute
                ),
                Toast.LENGTH_LONG
        ).show();
        alarmListchange();
    }
    public void unSetAlarm(AlarmData alarm) {
        if (alarm == null || isIdAllowed(alarm.id)) {
            return;
        }
        alarm.enabled = false;

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, AlarmReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }

        pendingIntent.cancel();
        alarmListchange();
    }

    private boolean isIdAllowed(int id){
        for(AlarmData alarm:alarmList){
            if(id == alarm.id){
                return false;
            }
        }
        return true;
    }
    public boolean addNewAlarm(AlarmData alarm) {
        Log.d("TabbyClock_coment", String.format("0length: %d",alarmList.size()));
        if(!isIdAllowed(alarm.id)){
            return false;
        }

        alarmList.add(alarm);
        setAlarm(alarm);
        Log.d("TabbyClock_coment", String.format("length: %d",alarmList.size()));
        alarmListchange();
        return true;
    }

    public boolean removeAlarm(AlarmData alarm){
        if(isIdAllowed(alarm.id)){
            return false;
        }

        unSetAlarm(alarm);
        alarmList.remove(alarm);

        alarmListchange();
        return true;
    }

    public int getNewID() {
        boolean isEnd = true;
        int id = 0;
        while(isEnd){
            id++;
            isEnd = !isIdAllowed(id);
        }
        return id;
    }

    private void alarmListchange(){
        AlarmStorage.saveAlarms(context, alarmList);
    }
    @NonNull
    @Override
    public Iterator<AlarmData> iterator() {
        return alarmList.iterator();
    }
}