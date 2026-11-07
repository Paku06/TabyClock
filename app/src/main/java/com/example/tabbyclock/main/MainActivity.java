package com.example.tabbyclock.main;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.tabbyclock.Windows.AlarmItem;
import com.example.tabbyclock.tabbyAlarmMenager.AlarmList;
import com.example.tabbyclock.R;
import com.example.tabbyclock.Windows.AddNewAlarmWindow;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.example.tabbyclock.tabbyAlarmMenager.*;

public class MainActivity extends AppCompatActivity {
    private AlarmList alarmList;
    private LinearLayout alarmContainer;
    public static MainActivity mainActivity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        mainActivity = this;

        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        alarmContainer = findViewById(R.id.alarmContainer);

        initAddAlarmButtons();
        alarmList = new AlarmList(this);
        for(Alarm alarm: alarmList){
            addNewAlarmToContainer(alarm);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void initAddAlarmButtons() {
        FloatingActionButton addAlarmButton = findViewById(R.id.addAlarmButton);

        addAlarmButton.setContentDescription("Otwórz okno");

        addAlarmButton.setOnClickListener(v -> {
            AddNewAlarmWindow.initAddAlarmWindow();
        });
    }

    public AlarmItem addNewAlarmToContainer(Alarm alarm) {
        if (alarmContainer == null) {
            Toast.makeText(this, "Nie znaleziono alarmContainer", Toast.LENGTH_LONG).show();
            return null;
        }

        AlarmItem alarmItem = new AlarmItem(this, alarm);

        alarmContainer.addView(alarmItem);

        return alarmItem;
    }

    public AlarmList getAlarmList(){
        return alarmList;
    }

    public LinearLayout getAlarmContainer() {
        return alarmContainer;
    }
}