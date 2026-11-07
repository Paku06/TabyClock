package com.example.tabbyclock.tabbyAlarmMenager;

import android.os.Build;

import com.example.tabbyclock.Windows.AlarmItem;
import com.example.tabbyclock.time.Time;

import java.io.Serializable;
import java.util.ArrayList;

public abstract class Alarm implements Serializable {
    protected ArrayList<AlarmData> repetitionList;
    protected int hour;
    protected int minute;
    private boolean enabled;
    private AlarmItem gui;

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
    public abstract void active(AlarmData alarmData);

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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                return repetitionList.getFirst().id;
            }
        }
        return 0;
    }
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if(gui != null) {
            gui.setAlarmSwitch();
        }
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
    public void setHour(int hour) {
        this.hour = hour;
    }
    public void setMinute(int minute){
        this.minute = minute;
    }
    public void setGui(AlarmItem alarmItem){
        this.gui = alarmItem;
    }
    public AlarmItem getGui(){
        return gui;
    }
    public boolean isEnabled() {
        return enabled;
    }

    public abstract String getType();

    public void clear(){
        for(AlarmData data: repetitionList){
            IdMenager.removeId(data.id);
        }

        repetitionList.clear();
    }
}
