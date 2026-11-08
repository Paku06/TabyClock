package com.example.tabbyclock.tabbyAlarmMenager;

import com.example.tabbyclock.main.MainActivity;

import java.util.ArrayList;

public class IdMenager {
    private static ArrayList<Integer> idList;

    public static void init(AlarmStorage alarmStorage){
        idList = alarmStorage.loadIdList();
    }

    public static void save(AlarmStorage alarmStorage) {
        alarmStorage.saveIdList(idList);
    }

    public static void removeId(int id){
        int index = -1;
        for(int i=0;i<idList.size() && index == -1;i++){
            if(id == idList.get(i)){
                index = i;
            }
        }

        if(index != -1) {
            idList.remove(index);
        }
    }

    public static boolean isIdAllowed(int id){
        for(int idFromList: idList){
            if(id == idFromList){
                return false;
            }
        }

        return true;
    }
    public static int getNewId(){
        int id = 1;
        while(!isIdAllowed(id)){
            id ++;
        }

        idList.add(id);

        return id;
    }
}
