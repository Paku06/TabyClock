package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;

import com.example.tabbyclock.time.Time;

import java.util.ArrayList;

public class RegularAlarm extends Alarm{
    public final int NUMBER_OF_REPETITION = 10;
    private int gapDays;
    private int modDays;
    public RegularAlarm(int hour, int minute, int gapDays, int modDays) {
        super(hour, minute);
        this.gapDays = gapDays;
        this.modDays = modDays;
    }

    public RegularAlarm(ArrayList<AlarmData> repetitionList, int hour, int minute, boolean enabled, int gapDays, int modDays) {
        super(repetitionList, hour, minute, enabled);
        this.gapDays = gapDays;
        this.modDays = modDays;
    }

    @Override
    public void addRepetitions() {
        for(int i=0;i<NUMBER_OF_REPETITION;i++){
            repetitionList.add(new AlarmData(IdMenager.getNewId(),Time.getNextAlarmRegular(hour,minute,modDays,gapDays,i)));
        }
    }

    @Override
    public void active(AlarmData alarmData, Context context) {
        repetitionList.add(new AlarmData(IdMenager.getNewId(),Time.getNextAlarmRegular(hour,minute,modDays,gapDays,NUMBER_OF_REPETITION-1)));
    }

    @Override
    public int getType() {
        return AlarmList.ALARM_TYPE_REGULAR;
    }
}
