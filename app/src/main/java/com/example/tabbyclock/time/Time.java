package com.example.tabbyclock.time;

import java.util.Calendar;

public class Time {
    public static final int DAYS_IN_WEEK = 7;
    public static final int DAY_SHIFT = 5;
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

    static public long getTimeUntilAlarm(long timeInMillis) {
        long currentTime = System.currentTimeMillis();
        long difference = timeInMillis - currentTime;

        if (difference <= 0) {
            return -1;
        }

        return difference;
    }

    static public String getTimeUntilAlarmFormatted(long timeInMillis) {
        long difference = getTimeUntilAlarm(timeInMillis);

        if (difference < 0) {
            return "Alarm już minął";
        }

        long totalMinutes = difference / (1000 * 60);
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;

        if(hours > 0) {
            return String.format(
                    java.util.Locale.getDefault(),
                    "czas do alarmu: %d godz. %d min.",
                    hours,
                    minutes
            );
        }
        else{
            long seconds = (difference / 1000) % 60;
            return String.format(
                    java.util.Locale.getDefault(),
                    "czas do alarmu: %d min. %d sek.",
                    minutes,
                    seconds
            );
        }
    }
    static private Calendar getCurrentDate(int hour,int minute){
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar;
    }

    static public long getNextAlarmRegular(int hour,int minute, int gap, int nextDate,int numberOfgaps){
        Calendar calendar = getCurrentDate(hour,minute);
        int currentDay = CurrentDay();

        calendar.add(Calendar.DAY_OF_YEAR, nextDate - currentDay);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, gap);
        }

        calendar.add(Calendar.DAY_OF_YEAR, numberOfgaps*gap);

        return calendar.getTimeInMillis();
    }
    static public long getNextAlarm(int hour,int minute){
        Calendar calendar = getCurrentDate(hour,minute);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        return calendar.getTimeInMillis();
    }
    static public long getNextWeeklyAlarm(int dayOfWeek, int hour, int minute){
        Calendar calendar = getCurrentDate(hour,minute);

        calendar.add(Calendar.DAY_OF_YEAR, (dayOfWeek - currentDayOfWeek() + DAYS_IN_WEEK)%DAYS_IN_WEEK);

        return  calendar.getTimeInMillis();
    }

    static public int currentDayOfWeek(){
        Calendar calendar = Calendar.getInstance();
        return (calendar.get(Calendar.DAY_OF_WEEK)+DAY_SHIFT)%DAYS_IN_WEEK;
    }

    static public int CurrentDay(){
        return (int)(System.currentTimeMillis() / (1000L * 60 * 60 * 24));
    }
}
