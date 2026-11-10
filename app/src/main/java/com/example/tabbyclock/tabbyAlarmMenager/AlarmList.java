package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.tabbyclock.main.MainActivity;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;


public class AlarmList implements Serializable{
    public static final int ALARM_TYPE_SINGLE = 0;
    public static final int ALARM_TYPE_WEEKLY = 1;
    private static ArrayList<Alarm> alarmList;
    private static AlarmStorage alarmStorage;
    public static void init(Context context){
        Log.d("TabbyClock_comment","alarm list init");

        alarmStorage = new AlarmStorage(context);

        alarmList = alarmStorage.loadAlarms();
        IdMenager.init(alarmStorage);
    }

    public static void alarmActive(int id, Context context){
        Log.d("TabbyClock_comment","alarm list active");

        for (Alarm alarm : alarmList) {
            for (AlarmData data: alarm.getRepetitionList()) {
                if (data.id == id) {
                    Log.d("TabbyClock_comment", "active alarm find");

                    alarm.active(data, context);


                    alarmListchange();
                    return;
                }
            }
        }
    }

    public static void setAlarm(Alarm alarm){
        if(alarm.isEnabled()){
            return ;
        }

        alarm.setEnabled(true);

        alarm.addRepetitions();

        for(AlarmData data: alarm.getRepetitionList()){
            TabbyAlarmMenager.setAlarm(MainActivity.mainActivity,data.id,data.timeInMillis);
        }

        alarmListchange();
    }


    public static void unSetAlarm(Alarm alarm){
        if(!alarm.isEnabled()){
            return;
        }
        alarm.setEnabled(false);

        for(AlarmData data:alarm.getRepetitionList()){
            TabbyAlarmMenager.unSetAlarm(MainActivity.mainActivity, data.id);
        }

        alarm.clear();

        alarmListchange();
    }



    private static void addNewAlarm(Alarm alarm){
        alarmList.add(alarm);

        setAlarm(alarm);

        MainActivity.mainActivity.addNewAlarmToContainer(alarm);
    }
    public static void addNewSingleAlarm(int hour, int minute) {
        SingleAlarm alarm = new SingleAlarm(hour,minute);

        addNewAlarm(alarm);
    }

    public static void addNewWeeklyAlarm(ArrayList<Integer> dayList, int hour,int minute){
        WeeklyAlarm alarm = new WeeklyAlarm(hour,minute,dayList);

        addNewAlarm(alarm);
    }

    public static void removeAlarm(Alarm alarm){
        unSetAlarm(alarm);

        alarmList.remove(alarm);
        for(AlarmData data: alarm.getRepetitionList()){
            IdMenager.removeId(data.id);
        }

        alarmListchange();
    }



    static void alarmListchange(){
        alarmStorage.saveAlarms(alarmList);
        IdMenager.save(alarmStorage);
    }

    public static ArrayList<Alarm> getList() {
        return alarmList;
    }
}