package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;
import android.os.Build;
import android.util.Log;

import com.example.tabbyclock.gui.AlarmItem;
import com.example.tabbyclock.time.Time;
import com.example.tabbyclock.time.Updatable;

import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;

public abstract class Alarm implements Serializable{
    protected ArrayList<AlarmData> repetitionList;
    protected int hour;
    protected int minute;
    private boolean enabled;
    public Alarm(ArrayList<AlarmData> repetitionList,int hour,int minute,boolean enabled){
        this.repetitionList = repetitionList;
        this.hour = hour;
        this.minute = minute;
        this.enabled = enabled;
    }
    public Alarm(int hour, int minute) {
        this.repetitionList = new ArrayList<>();
        this.hour = hour;
        this.minute = minute;
        this.enabled = false;
    }

    public abstract void addRepetitions();
    public abstract void active(AlarmData alarmData, Context context);

    public long getNextAlarm(){
        if(!repetitionList.isEmpty()){
            return repetitionList.get(0).timeInMillis;
        }
        return 0;
    }

    public int getNextAlarmHour(){
        return Time.getHour(getNextAlarm());
    }
    public int getNextAlarmMinute(){
        return Time.getMinute(getNextAlarm());
    }

    public int getNextAlarmId(){
        if(!repetitionList.isEmpty()){
            return repetitionList.get(0).id;
        }
        return 0;
    }
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    public ArrayList<AlarmData> getRepetitionList() {
        return repetitionList;
    }
    public int getMinute() {
        return minute;
    }
    public int getHour() {
        return hour;
    }
    public boolean isEnabled() {
        return enabled;
    }

    public abstract int getType();

    public void clear(){
        for(AlarmData data: repetitionList){
            IdMenager.removeId(data.id);
        }

        repetitionList.clear();
    }

    protected void removeRepetition(AlarmData alarmData){
        IdMenager.removeId(alarmData.id);
        repetitionList.remove(alarmData);
    }
    protected class comparator implements Comparator<AlarmData> {
        @Override
        public int compare(AlarmData data1, AlarmData data2) {
            return Long.compare(data1.timeInMillis,data2.timeInMillis);
        }
    }


}
