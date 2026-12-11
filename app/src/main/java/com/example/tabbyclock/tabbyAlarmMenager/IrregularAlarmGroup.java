package com.example.tabbyclock.tabbyAlarmMenager;

import java.util.ArrayList;
import java.util.Comparator;

public class IrregularAlarmGroup {
    private static ArrayList<Integer> daysList;
    private static String name;
    public IrregularAlarmGroup(ArrayList<Integer> daysList,String name){
        this.daysList = daysList;
        this.name = name;
    }

    public ArrayList<Integer> getDaysList(){
        daysList.sort(new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
                return Integer.compare(o1,o2);
            }
        });

        return daysList;
    }

    public void removeDay(Integer day){
        int index = -1;
        for(int i=0;i<daysList.size() && index==-1;i++){
            if(daysList.get(i).equals(day)){
                index = i;
            }
        }

        if(index!=-1){
            daysList.remove(index);
        }
    }

    public void addDay(Integer day){
        daysList.add(day);
    }

    public static String getName() {
        return name;
    }

    public static void setName(String name) {
        IrregularAlarmGroup.name = name;
    }
}
