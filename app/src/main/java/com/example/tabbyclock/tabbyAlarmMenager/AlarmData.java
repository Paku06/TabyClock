package com.example.tabbyclock;

public class AlarmData {
    public int id;
    public int hour;
    public int minute;
    public boolean enabled;

    public AlarmData(int id, int hour, int minute, boolean enabled) {
        this.id = id;
        this.hour = hour;
        this.minute = minute;
        this.enabled = enabled;
    }

    public AlarmData(int hour,int minute,boolean enabled){
        this.enabled = enabled;
        this.hour = hour;
        this.minute = minute;
    }
}