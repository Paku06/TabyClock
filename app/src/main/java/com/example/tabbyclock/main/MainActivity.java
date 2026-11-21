package com.example.tabbyclock.main;

import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tabbyclock.gui.AlarmContainer;
import com.example.tabbyclock.gui.AlarmItem;
import com.example.tabbyclock.tabbyAlarmMenager.AlarmList;
import com.example.tabbyclock.R;
import com.example.tabbyclock.gui.AddNewAlarmWindow;
import com.example.tabbyclock.time.Updater;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.example.tabbyclock.tabbyAlarmMenager.*;

public class MainActivity extends AppCompatActivity {
    private static AlarmContainer alarmContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        Updater.init();
        //alarmContainer = findViewById(R.id.alarmContainer);

        Log.d("TabbyClock_comment","xd1");
        alarmContainer = findViewById(R.id.alarmContainer);
        Log.d("TabbyClock_comment","xd2");


        initAddAlarmButtons();
        AlarmList.init(this);
        for(Alarm alarm: AlarmList.getList()){
            alarmContainer.addNewAlarmToContainer(alarm);
        }

        Log.d("TabbyClock_comment","xd");


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void initAddAlarmButtons() {
        FloatingActionButton addAlarmButton = findViewById(R.id.addAlarmButton);

        addAlarmButton.setOnClickListener(v -> {
            AddNewAlarmWindow addNewAlarmWindow = new AddNewAlarmWindow(this, alarmContainer);
            addNewAlarmWindow.openWindow();
        });
    }
/*
    public static void addNewAlarmToContainer(Alarm alarm) {
        if (alarmContainer == null) {
            Toast.makeText(this,"Nie znaleziono alarmContainer", Toast.LENGTH_LONG).show();
        }

        AlarmItem alarmItem = new AlarmItem(this, alarm);

        alarmContainer.addView(alarmItem);
    }

    public static void removeAlarmFromContainer(AlarmItem alarmItem){
        alarmContainer.removeView(alarmItem);
        Updater.remove(alarmItem);
    }
    */

}