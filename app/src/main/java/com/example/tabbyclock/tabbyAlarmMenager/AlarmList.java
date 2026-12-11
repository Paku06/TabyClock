package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.tabbyclock.gui.AlarmContainer;
import com.example.tabbyclock.time.Time;

import java.io.Serializable;
import java.util.ArrayList;


public class AlarmList implements Serializable{
    public static final int ALARM_TYPE_SINGLE = 0;
    public static final int ALARM_TYPE_WEEKLY = 1;
    public static final int ALARM_TYPE_REGULAR = 2;
    public static final int ALARM_TYPE_IRREGULAR = 3;
    private static ArrayList<Alarm> alarmList;
    private static AlarmStorage alarmStorage;
    private static Context context;

    public static void init(@NonNull Context newContext){
        context = newContext.getApplicationContext();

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

                    alarm.removeRepetition(data);
                    alarm.active(data, context);

                    alarmListchange();
                    return;
                }
            }
        }
    }

    public static void setAlarm(Alarm alarm){
        Log.d("TabbyClock_comment","alarm start set");
        if(alarm.isEnabled()){
            return ;
        }

        alarm.setEnabled(true);

        alarm.addRepetitions();
        Log.d("TabbyClock_comment","repetition added");

        for(AlarmData data: alarm.getRepetitionList()){
            TabbyAlarmMenager.setAlarm(context,data.id,data.timeInMillis);
        }

        alarmListchange();
    }


    public static void unSetAlarm(Alarm alarm){
        if(!alarm.isEnabled()){
            return;
        }
        alarm.setEnabled(false);

        for(AlarmData data:alarm.getRepetitionList()){
            TabbyAlarmMenager.unSetAlarm(context, data.id);
        }

        alarm.clear();

        alarmListchange();
    }



    /*private static void addNewAlarm(Alarm alarm){
        alarmList.add(alarm);

        setAlarm(alarm);

        MainActivity.addNewAlarmToContainer(alarm);
    }*/

    public static void addNewAlarm(Alarm alarm, AlarmContainer alarmContainer){
        alarmList.add(alarm);

        setAlarm(alarm);
        Log.d("TabbyClock_comment","new alarm set");

        alarmContainer.addNewAlarmToContainer(alarm);
        Log.d("TabbyClock_comment","new alarm added to alarmContainer");
    }

    /*public static void addNewSingleAlarm(int hour, int minute, AlarmContainer alarmContainer) {
        SingleAlarm alarm = new SingleAlarm(hour,minute);

        addNewAlarm(alarm,alarmContainer);
    }

    public static void addNewWeeklyAlarm(ArrayList<Integer> dayList, int hour,int minute, AlarmContainer alarmContainer){
        WeeklyAlarm alarm = new WeeklyAlarm(hour,minute,dayList);

        addNewAlarm(alarm,alarmContainer);
    }

    public static void addNewIrregularAlarm(ArrayList<Integer> dayList, int hour,int minute, AlarmContainer alarmContainer){
        IrregularAlarm alarm = new IrregularAlarm(hour,minute,dayList);

        addNewAlarm(alarm,alarmContainer);
    }

    public static void  addNewRegularAlarm(int hour,int minute,int gap, int shift, AlarmContainer alarmContainer){
        RegularAlarm alarm = new RegularAlarm(hour,minute,gap, Time.getCurrentDay()+shift);
        Log.d("TabbyClock_comment","regular alarm created");

        addNewAlarm(alarm,alarmContainer);
    }*/

    public static void removeAlarm(Alarm alarm){
        unSetAlarm(alarm);

        alarmList.remove(alarm);
        for(AlarmData data: alarm.getRepetitionList()){
            IdMenager.removeId(data.id);
        }

        alarmListchange();
    }



    static void alarmListchange(){
        Log.d("TabbyClock_comment","alarms storage started");
        alarmStorage.saveAlarms(alarmList);
        Log.d("TabbyClock_comment","alarm storage end");
        IdMenager.save(alarmStorage);
    }

    public static ArrayList<Alarm> getList() {
        return alarmList;
    }
}