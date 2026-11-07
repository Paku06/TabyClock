package com.example.tabbyclock.tabbyAlarmMenager;

import androidx.annotation.NonNull;

import com.example.tabbyclock.main.MainActivity;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;

public class AlarmList implements Iterable<Alarm>, Serializable {
    private ArrayList<Alarm> alarmList;
    public AlarmList(){
        alarmList = AlarmStorage.loadAlarms();
        IdMenager.init();
    }

    public void alarmActive(int id){
        for (Alarm alarm : alarmList) {
            for (AlarmData data : alarm.getRepetitionList()) {
                if (data.id == id) {

                    alarm.active(data);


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

        alarm.addRepetitions();

        for(AlarmData data: alarm.getRepetitionList()){
            TabbyAlarmMenager.setAlarm(data.id,data.timeInMillis);
        }

        alarmListchange();
    }


    public void unSetAlarm(Alarm alarm){
        if(!alarm.isEnabled()){
            return;
        }
        alarm.setEnabled(false);

        for(AlarmData data:alarm.getRepetitionList()){
            TabbyAlarmMenager.unSetAlarm(data.id);
        }

        alarm.clear();

        alarmListchange();
    }



    private void addNewAlarm(Alarm alarm){
        alarmList.add(alarm);

        setAlarm(alarm);

        MainActivity.mainActivity.addNewAlarmToContainer(alarm);
    }
    public void addNewSingleAlarm(int hour, int minute) {
        SingleAlarm alarm = new SingleAlarm(hour,minute);

        addNewAlarm(alarm);
    }

    public void addNewWeeklyAlarm(ArrayList<Integer> dayList, int hour,int minute){
        WeeklyAlarm alarm = new WeeklyAlarm(hour,minute,dayList);

        addNewAlarm(alarm);
    }

    public void removeAlarm(Alarm alarm){
        unSetAlarm(alarm);

        alarmList.remove(alarm);
        for(AlarmData data: alarm.getRepetitionList()){
            IdMenager.removeId(data.id);
        }

        alarmListchange();
    }



    private void alarmListchange(){
        AlarmStorage.saveAlarms(alarmList);
        IdMenager.save();
    }
    @NonNull
    @Override
    public Iterator<Alarm> iterator() {
        return alarmList.iterator();
    }
}