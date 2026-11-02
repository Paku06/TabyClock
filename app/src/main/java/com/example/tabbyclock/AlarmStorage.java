package com.example.tabbyclock;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class AlarmStorage {

    private static final String PREFS_NAME = "TabbyClockPrefs";
    private static final String ALARMS_KEY = "alarms";

    // ZAPISYWANIE ALARMÓW
    public static void saveAlarms(Context context, ArrayList<AlarmData> alarms) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        JSONArray array = new JSONArray();

        try {
            for (AlarmData alarm : alarms) {

                JSONObject object = new JSONObject();

                object.put("id", alarm.id);
                object.put("hour", alarm.hour);
                object.put("minute", alarm.minute);
                object.put("enabled", alarm.enabled);

                array.put(object);
            }

            prefs.edit()
                    .putString(ALARMS_KEY, array.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // WCZYTYWANIE ALARMÓW
    public static ArrayList<AlarmData> loadAlarms(Context context) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        String json = prefs.getString(ALARMS_KEY, "[]");

        ArrayList<AlarmData> alarms = new ArrayList<>();

        try {
            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {

                JSONObject object = array.getJSONObject(i);

                AlarmData alarm = new AlarmData(
                        object.getInt("id"),
                        object.getInt("hour"),
                        object.getInt("minute"),
                        object.getBoolean("enabled")
                );

                alarms.add(alarm);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return alarms;
    }


    // USUWANIE WSZYSTKICH ZAPISANYCH ALARMÓW
    public static void clearAlarms(Context context) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        prefs.edit()
                .remove(ALARMS_KEY)
                .apply();
    }
}