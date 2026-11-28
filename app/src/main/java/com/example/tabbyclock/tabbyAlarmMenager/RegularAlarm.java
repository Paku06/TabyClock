package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;

import com.example.tabbyclock.time.Time;

import java.util.ArrayList;

public class RegularAlarm extends Alarm{
    public final int NUMBER_OF_REPETITION = 1;
    private int gap;
    private int nextDate;
    public RegularAlarm(int hour, int minute, int gap, int nextDate) {
        super(hour, minute);
        this.gap = gap;
        this.nextDate = nextDate;
    }

    public RegularAlarm(ArrayList<AlarmData> repetitionList, int hour, int minute, boolean enabled, int gap, int nextDate) {
        super(repetitionList, hour, minute, enabled);
        this.gap = gap;
        this.nextDate = nextDate;
    }

    @Override
    public void addRepetitions() {
        setNextDate();

        for(int i=0;i<NUMBER_OF_REPETITION;i++){
            repetitionList.add(new AlarmData(IdMenager.getNewId(),Time.getNextAlarmRegular(hour,minute, gap, nextDate,i)));
        }
    }

    @Override
    public void active(AlarmData alarmData, Context context) {
        setNextDate();

        int id = IdMenager.getNewId();
        long timeInMillis = Time.getNextAlarmRegular(hour,minute, nextDate, gap, NUMBER_OF_REPETITION-1);

        repetitionList.add(new AlarmData(id,timeInMillis));
        TabbyAlarmMenager.setAlarm(context,id,timeInMillis);
    }

    @Override
    public int getType() {
        return AlarmList.ALARM_TYPE_REGULAR;
    }

    private void setNextDate(){
        while(nextDate < Time.getCurrentDay()){
            nextDate += gap;
        }
    }
    public int getGap() {
        return gap;
    }

    public int getNextDate() {
        return nextDate;
    }
}
