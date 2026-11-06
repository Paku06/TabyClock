package com.example.tabbyclock.tabbyAlarmMenager;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import com.example.tabbyclock.time.Time;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;

public class Alarm implements Serializable {
    private ArrayList<AlarmData> list;
    private boolean regularity;
    private boolean single;
    private boolean enabled;
    private int hour;
    private int minute;

    public Alarm(){
        list = new ArrayList<>();
    }

    public Alarm(boolean regularity, boolean single, boolean enabled, int hour, int minute) {
        this.list = new ArrayList<>();
        this.regularity = regularity;
        this.single = single;
        this.enabled = enabled;
        this.hour = hour;
        this.minute = minute;
    }
    public Alarm(boolean regularity,boolean single){
        list = new ArrayList<>();
        this.regularity = regularity;
        this.single = single;
        this.enabled = false;
    }

    public void addRepetition(int hour,int minute, int id){
        this.hour = hour;
        this.minute = minute;

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        list.add(new AlarmData(id,calendar.getTimeInMillis()));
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
}
