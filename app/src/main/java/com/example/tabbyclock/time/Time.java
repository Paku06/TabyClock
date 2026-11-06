package com.example.tabbyclock.time;

import java.util.Calendar;

public class Time {
    public static int getHour(long timeInMilis){
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeInMilis);
        return calendar.get(Calendar.HOUR);
    }
    public static int getMinute(long timeInMilis){
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeInMilis);
        return calendar.get(Calendar.MINUTE);
    }
}
