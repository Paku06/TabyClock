package com.example.tabbyclock.tabbyAlarmMenager;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Pair;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;

public class AlarmData implements Serializable{
    public int id;
    public long timeInMillis;

    public AlarmData(int id,long timeInMillis){
        this.id = id;
        this.timeInMillis = timeInMillis;
    }
}