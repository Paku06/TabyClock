package com.example.tabbyclock.gui;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.example.tabbyclock.R;
import com.example.tabbyclock.main.MainActivity;
import com.example.tabbyclock.tabbyAlarmMenager.Alarm;
import com.example.tabbyclock.time.Updater;

public class AlarmContainer extends LinearLayout {
    private Context context;

    public AlarmContainer(Context context, AttributeSet attrs) {
        super(context, attrs);

        this.context = context;

        setOrientation(VERTICAL);
    }

    public void addNewAlarmToContainer(Alarm alarm) {

        Log.d("TabbyClock_comment","st");
        AlarmItem alarmItem = new AlarmItem(context, alarm,this);

        Log.d("TabbyClock_comment","pol");

        addView(alarmItem);
    }

    public void removeAlarmFromContainer(AlarmItem alarmItem){
        removeView(alarmItem);
        Updater.remove(alarmItem);
    }
}
