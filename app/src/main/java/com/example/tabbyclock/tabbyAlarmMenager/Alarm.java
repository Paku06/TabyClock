package com.example.tabbyclock.tabbyAlarmMenager;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import com.example.tabbyclock.Windows.AlarmItem;
import com.example.tabbyclock.time.Time;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;

public class Alarm implements Serializable {
    private ArrayList<AlarmData> list;
    private boolean regularity;
    private boolean single;
    private boolean enabled;
    private boolean weekly;
    private int hour;
    private int minute;
    private AlarmItem gui;
    public Alarm(){
        list = new ArrayList<>();
    }

    public Alarm(boolean regularity, boolean single, boolean enabled, int hour, int minute, boolean weekly) {
        this.list = new ArrayList<>();
        this.regularity = regularity;
        this.single = single;
        this.enabled = enabled;
        this.hour = hour;
        this.minute = minute;
        this.weekly = weekly;
    }
    public Alarm(boolean regularity,boolean single, boolean weekly){
        list = new ArrayList<>();
        this.regularity = regularity;
        this.single = single;
        this.enabled = false;
        this.weekly = weekly;
    }

    public void addRepetition(int dayOfWeek,int hour,int minute, int id){
        this.hour = hour;
        this.minute = minute;

        list.add(new AlarmData(id,Time.getNextAlarm(dayOfWeek,hour,minute)));
    }

    public long getNextAlarm(){
        if(!list.isEmpty()){
            return list.get(0).timeInMillis;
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
        if(!list.isEmpty()){
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                return list.getFirst().id;
            }
        }
        return 0;
    }

    public boolean isEnabled() {
        return enabled;
    }
    public void setRegularity(boolean regularity) {
        this.regularity = regularity;
    }
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if(gui != null) {
            gui.setAlarmSwitch();
        }
    }
    public void setSingle(boolean singleUse) {
        this.single = singleUse;
    }
    public boolean isRegularity() {
        return regularity;
    }
    public boolean isSingle() {
        return single;
    }
    public ArrayList<AlarmData> getList() {
        return list;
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

    public boolean isWeekly() {
        return weekly;
    }

    public void setWeekly(boolean weekly) {
        this.weekly = weekly;
    }
}
