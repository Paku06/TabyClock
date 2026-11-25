package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;

import com.example.tabbyclock.main.MainActivity;
import com.example.tabbyclock.time.Time;

import java.util.ArrayList;
import java.util.Collection;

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
            repetitionList.add(new AlarmData(IdMenager.getNewId(), Time.getNextWeeklyAlarm(day,hour,minute)));
        }

        repetitionList.sort(new comparator());
    }

    @Override
    public void active(AlarmData alarmData, Context context) {
        IdMenager.removeId(alarmData.id);
        repetitionList.remove(alarmData);

        int newId = IdMenager.getNewId();
        long timeInMillis = Time.getNextWeeklyAlarm(Time.currentDayOfWeek(),hour,minute);

        repetitionList.add(new AlarmData(newId, timeInMillis));

        TabbyAlarmMenager.setAlarm(context,newId,timeInMillis);

        repetitionList.sort(new comparator());
    }

    @Override
    public int getType() {
        return AlarmList.ALARM_TYPE_WEEKLY;
    }

    public ArrayList<Integer> getDayList() {
        return dayList;
    }
}
