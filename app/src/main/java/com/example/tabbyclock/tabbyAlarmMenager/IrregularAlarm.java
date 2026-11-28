package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;

import com.example.tabbyclock.time.Time;

import java.util.ArrayList;

public class IrregularAlarm extends Alarm{
    private ArrayList<Integer> days;
    public IrregularAlarm(ArrayList<AlarmData> repetitionList, int hour, int minute, boolean enabled, ArrayList<Integer> days) {
        super(repetitionList, hour, minute, enabled);

        this.days = days;
    }

    public IrregularAlarm(int hour, int minute, ArrayList<Integer> days) {
        super(hour, minute);

        this.days = days;
    }

    private AlarmData addRepetition(int hour,int minute,int day){
        long timeInMillis = Time.getNextIrregularAlarm(hour,minute,day);

        if(timeInMillis == 0){
            return null;
        }

        int id = IdMenager.getNewId();

        AlarmData data = new AlarmData(id,timeInMillis);
        repetitionList.add(data);

        return data;
    }
    @Override
    public void addRepetitions() {
        for(Integer day: days){
            addRepetition(hour,minute,day);
        }

        if(repetitionList.isEmpty()){
            setEnabled(false);
        }
    }

    @Override
    public void active(AlarmData alarmData, Context context) {
        removeRepetition(alarmData);

        if(repetitionList.isEmpty()){
            setEnabled(false);
        }
    }

    @Override
    public int getType() {
        return AlarmList.ALARM_TYPE_IRREGULAR;
    }

    public ArrayList<Integer> getDays() {
        return days;
    }
}
