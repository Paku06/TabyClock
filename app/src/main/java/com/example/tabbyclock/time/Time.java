package com.example.tabbyclock.time;

import java.time.LocalDate;
import java.util.Calendar;

public class Time {
    public static final  String[] WEEK_DAYS_NAMES = {"PON.", "WT.", "ŚR", "CZW", "PT", "SOB.", "NIEDZ."};
    public static final String[] MONTHS = {"Styczeń","Luty","Marzec","Kwiecień","Maj","Czerwiec","Lipiec","Sierpień","Wrzesień","Pażdziernik","Listopad","Grudzień"};
    public static final int[] DAYS_IN_MONTHS = {31,29,31,30,31,30,31,31,30,31,30,31};
    public static final int FEB = 1;
    public static final int DAYS_IN_WEEK = 7;
    public static final int DAYS_IN_YEAR = 366;
    public static final int DAY_SHIFT = 5;

    public static final int DAY_OF_YEAR_29_FEB = 60;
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

        long totalSeconds = difference / 1000;
        long totalMinutes = totalSeconds / 60;
        long totalHours = totalMinutes / 60;
        long totalDays = totalHours / 24;
        long hours = totalHours % 24;
        long minutes = totalMinutes % 60;
        long seconds = totalSeconds % 60;

        if(totalDays > 0){
            if(totalDays == 1){
                return String.format(
                        java.util.Locale.getDefault(),
                        "czas do alarmu: %d dzień %d godz.",
                        totalDays,
                        hours
                );
            }
            return String.format(
                    java.util.Locale.getDefault(),
                    "czas do alarmu: %d dni %d godz.",
                    totalDays,
                    hours
            );
        }
        else if(totalHours > 0) {
            return String.format(
                    java.util.Locale.getDefault(),
                    "czas do alarmu: %d godz. %d min.",
                    totalHours,
                    minutes
            );
        }
        else{
            return String.format(
                    java.util.Locale.getDefault(),
                    "czas do alarmu: %d min. %d sek.",
                    minutes,
                    seconds
            );
        }
    }

    static public long getNextAlarmRegular(int hour,int minute, int gap, int nextDate,int numberOfgaps){
        Calendar calendar = getCurrentDate(hour,minute);
        int currentDay = getCurrentDay();

        calendar.add(Calendar.DAY_OF_YEAR, nextDate - currentDay);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, gap);
        }

        calendar.add(Calendar.DAY_OF_YEAR, numberOfgaps*gap);

        return calendar.getTimeInMillis();
    }
    static public long getNextSingleAlarm(int hour, int minute){
        Calendar calendar = getCurrentDate(hour,minute);


        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        return calendar.getTimeInMillis();
    }

    private static boolean isLeapYear(int year) {
        return (year % 400 == 0) || (year % 4 == 0 && year % 100 != 0);
    }
    static public long getNextIrregularAlarm(int hour,int minute,int day){
        Calendar calendar = getCurrentDate(hour,minute);

        int currentDay = getCurrentDay();

        calendar.add(Calendar.DAY_OF_YEAR,day - currentDay);

        if(calendar.getTimeInMillis() <= System.currentTimeMillis()){
            return 0;
        }

        return calendar.getTimeInMillis();
    }


    static public long getNextWeeklyAlarm(int dayOfWeek, int hour, int minute){
        Calendar calendar = getCurrentDate(hour,minute);

        calendar.add(Calendar.DAY_OF_YEAR, dayOfWeek - currentDayOfWeek());

        if(calendar.getTimeInMillis() <= System.currentTimeMillis()){
            calendar.add(Calendar.DAY_OF_YEAR, DAYS_IN_WEEK);
        }

        return  calendar.getTimeInMillis();
    }
    static private Calendar getCurrentDate(int hour,int minute){
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar;
    }
    static public int currentDayOfWeek(){
        Calendar calendar = Calendar.getInstance();
        return (calendar.get(Calendar.DAY_OF_WEEK)+DAY_SHIFT)%DAYS_IN_WEEK;
    }

    static public int getCurrentDay() {
        return (int) LocalDate.now().toEpochDay();
    }

    static public int getCurrentMonth(){
        Calendar calendar = Calendar.getInstance();
        return calendar.get(Calendar.MONTH);
    }

    static public int getCurrentYear(){
        Calendar calendar = Calendar.getInstance();
        return calendar.get(Calendar.YEAR);
    }
    static public int getFirstDayOfMonth(int year, int month) {
        return (int) LocalDate.of(year, month + 1, 1).toEpochDay();
    }

    static public int getFirstDayOfMonthWeekly(int year,int month){
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR,year);
        calendar.set(Calendar.MONTH,month);
        calendar.set(Calendar.DAY_OF_MONTH,1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return (calendar.get(Calendar.DAY_OF_WEEK)+DAY_SHIFT)%DAYS_IN_WEEK;
    }

    static public int getDaysInMonth(int year,int month){
        if(month == FEB && isLeapYear(year)){
            return DAYS_IN_MONTHS[FEB] + 1;
        }
        return DAYS_IN_MONTHS[month];
    }

}
