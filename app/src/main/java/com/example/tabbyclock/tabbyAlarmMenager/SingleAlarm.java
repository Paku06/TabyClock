package com.example.tabbyclock.tabbyAlarmMenager;

import  android.content.Context;
import android.util.Log;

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
        repetitionList.add(new AlarmData(IdMenager.getNewId(), Time.getNextAlarm(hour,minute)));
    }

    @Override
    public void active(AlarmData alarmData, Context context) {
        Log.d("TabbyClock_comment", "single alarm active. id: " + alarmData.id);

        Log.d("TabbyClock_comment", "Przed zmianą: " + isEnabled());
        setEnabled(false);
        Log.d("TabbyClock_comment", "Po zmianie: " + isEnabled());
        IdMenager.removeId(alarmData.id);
        repetitionList.remove(0);
    }

    @Override
    public int getType() {
        return AlarmList.ALARM_TYPE_SINGLE;
    }
}
