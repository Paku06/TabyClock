package com.example.tabbyclock.tabbyAlarmMenager;

import com.example.tabbyclock.time.Time;

import java.util.ArrayList;

public class SingleAlarm extends Alarm{
    public SingleAlarm(ArrayList<AlarmData> repetitionList, int hour, int minute, boolean enabled) {
        super(repetitionList,hour,minute,enabled);
    }

    public SingleAlarm(int hour, int minute){
        super(hour,minute);
    }

    @Override
    public void addRepetitions() {
        repetitionList.add(new AlarmData(IdMenager.getNewId(), Time.getNextAlarm(-1,hour,minute)));
    }

    @Override
    public void active(AlarmData alarmData) {
        setEnabled(false);
        IdMenager.removeId(alarmData.id);
        repetitionList.remove(alarmData);
    }

    @Override
    public String getType() {
        return "Single";
    }
}
