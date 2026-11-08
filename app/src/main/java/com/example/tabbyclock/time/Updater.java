package com.example.tabbyclock.time;

import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;

public class Updater {
    private static ArrayList<Updatable> list;
    private static Handler handler;

    private static Runnable updateRunnable;

    public static void init(){
        list = new ArrayList<>();
        handler = new Handler(Looper.getMainLooper());
        updateRunnable = new Runnable() {
            @Override
            public void run() {
                for (Updatable updatable : list) {
                    updatable.update();
                }

                handler.postDelayed(this, 1000);
            }
        };

        handler.removeCallbacks(updateRunnable);
        handler.post(updateRunnable);
    }

    public static void add(Updatable updatable){
        list.add(updatable);
    }

    public static void remove(Updatable updatable){
        list.remove(updatable);
    }

}
