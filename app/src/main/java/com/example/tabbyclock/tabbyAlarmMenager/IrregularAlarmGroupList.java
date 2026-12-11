package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class IrregularAlarmGroupList {
    public static ArrayList<IrregularAlarmGroup> groupsList;
    private static Context context;

    public static void  init(@NonNull Context newContext){
        context = newContext;

        AlarmStorage storage = new AlarmStorage(context);

        groupsList = storage.loadIrregularAlarmGroupList();

        /*groupsList = new ArrayList<>();
        listChange();*/
    }

    public static void removeGroup(IrregularAlarmGroup group){
        groupsList.remove(group);
        listChange();
    }
    public static void addNewGroup(IrregularAlarmGroup group){
        groupsList.add(group);
        listChange();
    }
    private static void listChange(){
        AlarmStorage storage = new AlarmStorage(context);
        storage.saveIrregularAlarmGroup(groupsList);
    }

    public static ArrayList<IrregularAlarmGroup> getGroupsList(){
        return groupsList;
    }
}
