package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class AlarmStorage {
    private  final String PREFS_NAME = "TabbyClockPrefs";
    private  final String ID_LIST_KEY = "idList";
    private  final String ALARMS_KEY = "alarms";
    public final String ALARM_DATA_ID_KEY = "AlarmData_id";
    private final String ALARM_DATA_TIME_KEY = "AlarmData_time";
    private final String ENABLED_KEY = "enabled";
    private final String HOUR_KEY = "hour";
    private final String MINUTE_KEY = "minute";
    private final String TYPE_KEY = "type";
    private final String REPETITION_LIST_KEY = "repetitionList";
    private final String DAYS_OF_WEEK = "days_of_week";
    private final String DAYS_GAP_KEY = "days_gap";
    private final String DAYS_MOD_KEY = "days_mod";
    private final String DAYS_LIST_KEY = "days_list";
    private final String DAYS_LIST_IRREGULAR_ALARM_GROUP_KEY = "days_list_irregular_alarm_group";
    private final String IRREGULAR_ALARM_GROUP_LIST_KEY = "irregular alarm group list";
    private final String IRREGULAR_ALARM_GROUP_NAME_KEY = "irregular alarm group";

    private final Context context;

    public AlarmStorage(Context context){
        this.context = context;
    }

    public void saveIrregularAlarmGroup(ArrayList<IrregularAlarmGroup> groupsList) {
        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        JSONArray groupsArray = new JSONArray();

        try {
            for (IrregularAlarmGroup group : groupsList) {
                JSONObject groupObject = new JSONObject();

                groupObject.put(DAYS_LIST_IRREGULAR_ALARM_GROUP_KEY,makeIntegerArray(group.getDaysList()));
                groupObject.put(IRREGULAR_ALARM_GROUP_NAME_KEY,group.getName());

                groupsArray.put(groupObject);
            }

            prefs.edit()
                    .putString(IRREGULAR_ALARM_GROUP_LIST_KEY, groupsArray.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private JSONArray makeAlarmDataArray(ArrayList<AlarmData> dataList) throws JSONException{
        JSONArray dataArray = new JSONArray();

        for (AlarmData data : dataList) {

            JSONObject dataObject = new JSONObject();

            dataObject.put(ALARM_DATA_ID_KEY, data.id);
            dataObject.put(ALARM_DATA_TIME_KEY, data.timeInMillis);

            dataArray.put(dataObject);
        }

        return dataArray;
    }

    private  JSONArray makeIntegerArray(ArrayList<Integer> arrayList){
        JSONArray jsonArray = new JSONArray();

        for (Integer day : arrayList) {
            jsonArray.put(day);
        }

        return jsonArray;
    }
    public void saveAlarms(ArrayList<Alarm> alarms) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        JSONArray alarmsArray = new JSONArray();

        try {
            for (Alarm alarm : alarms) {

                JSONObject alarmObject = new JSONObject();

                alarmObject.put(ENABLED_KEY, alarm.isEnabled());
                alarmObject.put(HOUR_KEY,alarm.getHour());
                alarmObject.put(MINUTE_KEY,alarm.getMinute());
                alarmObject.put(TYPE_KEY, alarm.getType());

                alarmObject.put(REPETITION_LIST_KEY, makeAlarmDataArray(alarm.getRepetitionList()));

                if(alarm instanceof WeeklyAlarm){
                    WeeklyAlarm weeklyAlarm = (WeeklyAlarm)alarm;
                    alarmObject.put(DAYS_OF_WEEK,makeIntegerArray(weeklyAlarm.getDayList()));
                }
                if(alarm instanceof RegularAlarm){
                    RegularAlarm regularAlarm = (RegularAlarm)alarm;
                    alarmObject.put(DAYS_GAP_KEY,regularAlarm.getGap());
                    alarmObject.put(DAYS_MOD_KEY,regularAlarm.getNextDate());
                }
                if(alarm instanceof  IrregularAlarm){
                    IrregularAlarm irregularAlarm = (IrregularAlarm)alarm;
                    alarmObject.put(DAYS_LIST_KEY,makeIntegerArray(irregularAlarm.getDays()));
                }

                alarmsArray.put(alarmObject);
            }

            prefs.edit()
                    .putString(ALARMS_KEY, alarmsArray.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private  ArrayList<Integer> getIntegerList(JSONArray jsonArray) throws JSONException {
        ArrayList<Integer> integerList =  new ArrayList<>();

        for (int i = 0; i < jsonArray.length(); i++) {
            integerList.add(jsonArray.getInt(i));
        }

        return integerList;
    }
    private  ArrayList<AlarmData> getDataList(JSONArray jsonArray) throws JSONException {
        ArrayList<AlarmData> dataList = new ArrayList<>();

        for (int j = 0; j < jsonArray.length(); j++) {
            JSONObject dataObject = jsonArray.getJSONObject(j);

            int id = dataObject.getInt(ALARM_DATA_ID_KEY);
            long timeInMillis = dataObject.getLong(ALARM_DATA_TIME_KEY);

            AlarmData data = new AlarmData(id, timeInMillis);

            dataList.add(data);
        }

        return dataList;
    }

    public ArrayList<IrregularAlarmGroup> loadIrregularAlarmGroupList(){
        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        String json = prefs.getString(IRREGULAR_ALARM_GROUP_LIST_KEY, "[]");

        ArrayList<IrregularAlarmGroup> groupsList = new ArrayList<>();

        try {
            JSONArray groupsArray = new JSONArray(json);

            for (int i = 0; i < groupsArray.length(); i++) {
                JSONObject groupObject = groupsArray.getJSONObject(i);

                ArrayList<Integer> daysList = getIntegerList(groupObject.getJSONArray(DAYS_LIST_IRREGULAR_ALARM_GROUP_KEY));
                String name = groupObject.getString(IRREGULAR_ALARM_GROUP_NAME_KEY);

                groupsList.add(new IrregularAlarmGroup(daysList,name));
            }
        }catch (Exception e) {
            e.printStackTrace();
        }

        return groupsList;
    }
    public ArrayList<Alarm> loadAlarms() {

        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        String json = prefs.getString(ALARMS_KEY, "[]");

        ArrayList<Alarm> alarms = new ArrayList<>();

        try {
            JSONArray alarmsArray = new JSONArray(json);

            for (int i = 0; i < alarmsArray.length(); i++) {

                JSONObject alarmObject = alarmsArray.getJSONObject(i);

                int hour = alarmObject.getInt(HOUR_KEY);
                int minute = alarmObject.getInt(MINUTE_KEY);
                boolean enabled = alarmObject.getBoolean(ENABLED_KEY);

                ArrayList<AlarmData> repetitionList = getDataList(alarmObject.getJSONArray(REPETITION_LIST_KEY));

                int type = alarmObject.getInt(TYPE_KEY);
                if(type == AlarmList.ALARM_TYPE_SINGLE){
                    alarms.add(new SingleAlarm(repetitionList,hour,minute,enabled));
                }
                else if(type == AlarmList.ALARM_TYPE_WEEKLY){
                    ArrayList<Integer> daysOfWeekList = getIntegerList(alarmObject.getJSONArray(DAYS_OF_WEEK));

                    alarms.add(new WeeklyAlarm(repetitionList,hour,minute,enabled, daysOfWeekList));
                }
                else if(type == AlarmList.ALARM_TYPE_REGULAR){
                    int daysGap = alarmObject.getInt(DAYS_GAP_KEY);
                    int daysMod = alarmObject.getInt(DAYS_MOD_KEY);

                    alarms.add(new RegularAlarm(repetitionList,hour,minute,enabled,daysGap,daysMod));
                }
                else if(type == AlarmList.ALARM_TYPE_IRREGULAR){
                    ArrayList<Integer> daysList = getIntegerList(alarmObject.getJSONArray(DAYS_LIST_KEY));

                    alarms.add(new IrregularAlarm(repetitionList,hour,minute,enabled,daysList));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return alarms;
    }


    public  void clearAlarms() {

        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        prefs.edit()
                .remove(ALARMS_KEY)
                .apply();
    }

    public  void saveIdList(ArrayList<Integer> idList) {
        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE
        );

        // Zamiana listy na tablicę liczb
        JSONArray jsonArray = new JSONArray();

        for (int id : idList) {
            jsonArray.put(id);
        }

        prefs.edit()
                .putString(ID_LIST_KEY, jsonArray.toString())
                .apply();
    }

    public  ArrayList<Integer> loadIdList() {
        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE
        );

        String json = prefs.getString(ID_LIST_KEY, "[]");
        ArrayList<Integer> idList = new ArrayList<>();

        try {
            JSONArray jsonArray = new JSONArray(json);

            for (int i = 0; i < jsonArray.length(); i++) {
                idList.add(jsonArray.getInt(i));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return idList;
    }
}