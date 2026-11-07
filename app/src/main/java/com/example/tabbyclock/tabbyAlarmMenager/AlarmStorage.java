package com.example.tabbyclock;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.tabbyclock.tabbyAlarmMenager.Alarm;
import com.example.tabbyclock.tabbyAlarmMenager.AlarmData;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class AlarmStorage {

    private static final String PREFS_NAME = "TabbyClockPrefs";
    private static final String ID_LIST_KEY = "idList";
    private static final String ALARMS_KEY = "alarms";

    public static void saveAlarms(Context context, ArrayList<Alarm> alarms) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        JSONArray alarmsArray = new JSONArray();

        try {
            for (Alarm alarm : alarms) {

                JSONObject alarmObject = new JSONObject();

                alarmObject.put("regularity", alarm.isRegularity());
                alarmObject.put("single", alarm.isSingle());
                alarmObject.put("enabled", alarm.isEnabled());
                alarmObject.put("hour",alarm.getHour());
                alarmObject.put("minute",alarm.getMinute());
                alarmObject.put("weekly",alarm.isWeekly());

                JSONArray dataArray = new JSONArray();

                for (AlarmData data : alarm.getList()) {

                    JSONObject dataObject = new JSONObject();

                    dataObject.put("id", data.id);
                    dataObject.put("timeInMillis", data.timeInMillis);

                    dataArray.put(dataObject);
                }

                alarmObject.put("list", dataArray);

                alarmsArray.put(alarmObject);
            }

            prefs.edit()
                    .putString(ALARMS_KEY, alarmsArray.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static ArrayList<Alarm> loadAlarms(Context context) {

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

                Alarm alarm = new Alarm(
                        alarmObject.getBoolean("regularity"),
                        alarmObject.getBoolean("single"),
                        alarmObject.getBoolean("enabled"),
                        alarmObject.getInt("hour"),
                        alarmObject.getInt("minute"),
                        alarmObject.getBoolean("weekly")
                );

                JSONArray dataArray = alarmObject.getJSONArray("list");

                for (int j = 0; j < dataArray.length(); j++) {

                    JSONObject dataObject = dataArray.getJSONObject(j);

                    int id = dataObject.getInt("id");
                    long timeInMillis = dataObject.getLong("timeInMillis");

                    AlarmData data = new AlarmData(id, timeInMillis);

                    alarm.getList().add(data);
                }

                alarms.add(alarm);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return alarms;
    }


    public static void clearAlarms(Context context) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        prefs.edit()
                .remove(ALARMS_KEY)
                .apply();
    }

    public static void saveIdList(Context context, ArrayList<Integer> idList) {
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

    public static ArrayList<Integer> loadIdList(Context context) {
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