package com.example.tabbyclock.tabbyAlarmMenager;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.tabbyclock.AlarmStorage;
import com.example.tabbyclock.main.MainActivity;
import com.example.tabbyclock.time.Time;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;

public class AlarmList implements Iterable<Alarm>, Serializable {
    private ArrayList<Alarm> alarmList;
    private MainActivity context;
    private ArrayList<Integer> idList;
    public AlarmList(MainActivity context){
        alarmList = AlarmStorage.loadAlarms(context);
        idList = AlarmStorage.loadIdList(context);

        this.context = context;
    }

    public void alarmActive(int id){
        for (Alarm alarm : alarmList) {
            for (AlarmData data : alarm.getList()) {
                if (data.id == id) {
                    if(alarm.isSingle()){
                        alarm.setEnabled(false);
                        removeId(id);
                        alarm.getList().remove(0);
                    }

                    alarmListchange();
                    return;
                }
            }
        }
    }
    public Alarm get(int index){
        return alarmList.get(index);
    }



    public void setAlarm(Alarm alarm){
        if(alarm.isEnabled()){
            return ;
        }

        alarm.setEnabled(true);

        if(alarm.isSingle() && alarm.getNextAlarm() == 0){
            alarm.addRepetition(-1,alarm.getHour(), alarm.getMinute(), getNewID());
        }

        for(AlarmData data: alarm.getList()){
            setAlarm(data.id,data.timeInMillis);
        }

        alarmListchange();
    }
    private void setAlarm(int id,long timeInMillis) {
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
        intent.putExtra("alarmId", id);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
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
                context,
                String.format(
                        java.util.Locale.getDefault(),
                        "Budzik zadzwoni za " + Time.getTimeUntilAlarmFormatted(timeInMillis)
                ),
                Toast.LENGTH_LONG
        ).show();


    }

    public void unSetAlarm(Alarm alarm){
        if(!alarm.isEnabled()){
            return;
        }
        alarm.setEnabled(false);

        for(AlarmData data:alarm.getList()){
            unSetAlarm(data.id);
        }
    }
    private void unSetAlarm(int id) {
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
        alarmListchange();
    }

    private boolean isIdAllowed(int id){
        for(int alarmId: idList){
            if(id == alarmId){
                return false;
            }
        }
        return true;
    }

    private void addNewAlarm(Alarm alarm){
        alarmList.add(alarm);

        setAlarm(alarm);

        alarm.setGui(context.addNewAlarmToContainer(alarm));
    }
    public void addNewSingleAlarm(int hour, int minute) {
        Alarm alarm = new Alarm(false,true,false);

        alarm.addRepetition(-1,hour,minute,getNewID());

        addNewAlarm(alarm);
    }

    public void addNewWeeklyAlarm(ArrayList<Integer> dayList, int hour,int minute){
        Log.d("TabbyClock_comment","xd");
        Alarm alarm = new Alarm(false,false,true);
        for(int day:dayList){
            alarm.addRepetition(day,hour,minute,getNewID());
        }

        addNewAlarm(alarm);
    }

    public void removeAlarm(Alarm alarm){
        unSetAlarm(alarm);

        alarmList.remove(alarm);
        for(AlarmData data: alarm.getList()){
            removeId(data.id);
        }

        alarmListchange();
    }

    private void removeId(int id){
        int index = -1;
        for(int i=0;i<idList.size() && index == -1;i++){
            if(id == idList.get(i)){
                index = i;
            }
        }
        if(index != -1){
            idList.remove(index);
        }
    }

    private int getNewID() {
        boolean isEnd = false;
        int id = 0;

        while(!isEnd){
            id++;
            isEnd = isIdAllowed(id);
        }

        idList.add(id);

        return id;
    }

    private void alarmListchange(){
        AlarmStorage.saveAlarms(context, alarmList);
        AlarmStorage.saveIdList(context,idList);
    }
    @NonNull
    @Override
    public Iterator<Alarm> iterator() {
        return alarmList.iterator();
    }
}