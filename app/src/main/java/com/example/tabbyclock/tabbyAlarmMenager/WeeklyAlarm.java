package com.example.tabbyclock.tabbyAlarmMenager;

import com.example.tabbyclock.time.Time;

import java.util.ArrayList;

public class WeeklyAlarm extends Alarm{
    private ArrayList<Integer> dayList;
    public WeeklyAlarm(ArrayList<AlarmData> repetitionList, int hour, int minute, boolean enabled, ArrayList<Integer> dayList) {
        super(repetitionList, hour, minute, enabled);
        this.dayList = dayList;
    }

    public WeeklyAlarm(int hour, int minute, ArrayList<Integer> dayList) {
        super(hour, minute);
        this.dayList = dayList;
    }

    @Override
    public void addRepetitions() {
        for(int day:dayList){
            repetitionList.add(new AlarmData(IdMenager.getNewId(), Time.getNextAlarm(day,hour,minute)));
        }
    }

    @Override
    public void active(AlarmData alarmData) {
        int newId = IdMenager.getNewId();
        long timeInMillis = Time.getNextAlarm(Time.currentDayOfWeek(),hour,minute);

        repetitionList.add(new AlarmData(newId, timeInMillis));

        TabbyAlarmMenager.setAlarm(newId,timeInMillis);
    }

    @Override
    public String getType() {
        return "Weekly";
    }

    public ArrayList<Integer> getDayList() {
        return dayList;
    }
}
