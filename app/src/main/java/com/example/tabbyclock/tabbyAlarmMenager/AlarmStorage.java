package com.example.tabbyclock.tabbyAlarmMenager;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.tabbyclock.main.MainActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class AlarmStorage {
    private static final String PREFS_NAME = "TabbyClockPrefs";
    private static final String ID_LIST_KEY = "idList";
    private static final String ALARMS_KEY = "alarms";

    private static JSONArray makeAlarmDataArray(ArrayList<AlarmData> dataList) throws JSONException{
        JSONArray dataArray = new JSONArray();

        for (AlarmData data : dataList) {

            JSONObject dataObject = new JSONObject();

            dataObject.put("id", data.id);
            dataObject.put("timeInMillis", data.timeInMillis);

            dataArray.put(dataObject);
        }

        return dataArray;
    }

    private static JSONArray makeIntegerArray(ArrayList<Integer> arrayList){
        JSONArray jsonArray = new JSONArray();

        for (Integer day : arrayList) {
            jsonArray.put(day);
        }

        return jsonArray;
    }
    public static void saveAlarms(ArrayList<Alarm> alarms) {

        SharedPreferences prefs = MainActivity.mainActivity.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        JSONArray alarmsArray = new JSONArray();

        try {
            for (Alarm alarm : alarms) {

                JSONObject alarmObject = new JSONObject();

                alarmObject.put("enabled", alarm.isEnabled());
                alarmObject.put("hour",alarm.getHour());
                alarmObject.put("minute",alarm.getMinute());
                alarmObject.put("type", alarm.getType());

                alarmObject.put("repetitionlist", makeAlarmDataArray(alarm.getRepetitionList()));

                if(alarm instanceof WeeklyAlarm){
                    WeeklyAlarm weeklyAlarm = (WeeklyAlarm)alarm;
                    alarmObject.put("dayList",makeIntegerArray(weeklyAlarm.getDayList()));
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

    private static ArrayList<Integer> getIntegerList(JSONArray jsonArray) throws JSONException {
        ArrayList<Integer> integerList =  new ArrayList<>();

        for (int i = 0; i < jsonArray.length(); i++) {
            integerList.add(jsonArray.getInt(i));
        }

        return integerList;
    }
    private static ArrayList<AlarmData> getDataList(JSONArray jsonArray) throws JSONException {
        ArrayList<AlarmData> dataList = new ArrayList<>();

        for (int j = 0; j < jsonArray.length(); j++) {
            JSONObject dataObject = jsonArray.getJSONObject(j);

            int id = dataObject.getInt("id");
            long timeInMillis = dataObject.getLong("timeInMillis");

            AlarmData data = new AlarmData(id, timeInMillis);

            dataList.add(data);
        }

        return dataList;
    }
    public static ArrayList<Alarm> loadAlarms() {

        SharedPreferences prefs = MainActivity.mainActivity.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        String json = prefs.getString(ALARMS_KEY, "[]");

        ArrayList<Alarm> alarms = new ArrayList<>();

        try {
            JSONArray alarmsArray = new JSONArray(json);

            for (int i = 0; i < alarmsArray.length(); i++) {

                JSONObject alarmObject = alarmsArray.getJSONObject(i);

                int hour = alarmObject.getInt("hour");
                int minute = alarmObject.getInt("minute");
                boolean enabled = alarmObject.getBoolean("enabled");
                ArrayList<AlarmData> repetitionlist = new ArrayList<>();

                ArrayList<AlarmData> repetitionList = getDataList(alarmObject.getJSONArray("repetitionlist"));

                String type = alarmObject.getString("type");
                if(type.equals("Single")){
                    alarms.add(new SingleAlarm(repetitionlist,hour,minute,enabled));
                }
                else if(type.equals("Weekly")){
                    ArrayList<Integer> dayList = getIntegerList(alarmObject.getJSONArray("dayList"));

                    alarms.add(new WeeklyAlarm(repetitionList,hour,minute,enabled,dayList));
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return alarms;
    }


    public static void clearAlarms() {

        SharedPreferences prefs = MainActivity.mainActivity.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        prefs.edit()
                .remove(ALARMS_KEY)
                .apply();
    }

    public static void saveIdList(ArrayList<Integer> idList) {
        SharedPreferences prefs = MainActivity.mainActivity.getSharedPreferences(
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

    public static ArrayList<Integer> loadIdList() {
        SharedPreferences prefs = MainActivity.mainActivity.getSharedPreferences(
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