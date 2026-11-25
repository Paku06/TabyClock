package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;

import com.example.tabbyclock.time.Time;

import java.util.ArrayList;

public class RegularAlarm extends Alarm{
    public final int NUMBER_OF_REPETITION = 1;
    private int gap;
    private int netxDate;
    public RegularAlarm(int hour, int minute, int gap, int nextDate) {
        super(hour, minute);
        this.gap = gap;
        this.netxDate = nextDate;
    }

    public RegularAlarm(ArrayList<AlarmData> repetitionList, int hour, int minute, boolean enabled, int gap, int nextDate) {
        super(repetitionList, hour, minute, enabled);
        this.gap = gap;
        this.netxDate = nextDate;
    }

    @Override
    public void addRepetitions() {
        setNextdate();

        for(int i=0;i<NUMBER_OF_REPETITION;i++){
            repetitionList.add(new AlarmData(IdMenager.getNewId(),Time.getNextAlarmRegular(hour,minute, gap, netxDate,i)));
        }
    }

    @Override
    public void active(AlarmData alarmData, Context context) {
        setNextdate();

        IdMenager.removeId(alarmData.id);

        int id = IdMenager.getNewId();
        long timeInMillis = Time.getNextAlarmRegular(hour,minute, netxDate, gap, NUMBER_OF_REPETITION-1);

        repetitionList.add(new AlarmData(id,timeInMillis));

        TabbyAlarmMenager.setAlarm(context,id,timeInMillis);
    }

    @Override
    public int getType() {
        return AlarmList.ALARM_TYPE_REGULAR;
    }

    private void setNextdate(){
        while(netxDate < Time.CurrentDay()){
            netxDate += gap;
        }
    }
    public int getGap() {
        return gap;
    }

    public int getNetxDate() {
        return netxDate;
    }
}
