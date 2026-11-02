package com.example.tabbyclock;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {
    private AlarmList alarmList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        initAddAlarmButtons();
        alarmList = new AlarmList(this);
        for(AlarmData alarm: alarmList){
            addNewAlarmToContainer(alarm);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void initAddAlarmButtons(){
        FloatingActionButton addAlarmButton = findViewById(R.id.addAlarmButton);

        addAlarmButton.setContentDescription("Otwórz okno");

        addAlarmButton.setOnClickListener(v -> {
            openAddAlarmWindow();
        });
    }

    private void openAddAlarmWindow(){
        View view = getLayoutInflater()
                .inflate(R.layout.add_alarm_window, null);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        NumberPicker hourPicker = view.findViewById(R.id.hourPicker);
        NumberPicker minutePicker = view.findViewById(R.id.minutePicker);

        hourPicker.setMinValue(0);
        hourPicker.setMaxValue(23);
        hourPicker.setFormatter(value -> String.format("%02d", value));

        minutePicker.setMinValue(0);
        minutePicker.setMaxValue(59);
        minutePicker.setFormatter(value -> String.format("%02d", value));

        Calendar calendar = Calendar.getInstance();

        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int currentMinute = calendar.get(Calendar.MINUTE);

        hourPicker.setValue(currentHour);
        minutePicker.setValue(currentMinute);

        Button acceptAlarmNewButton = view.findViewById(R.id.acceptNewAlarm);

        acceptAlarmNewButton.setOnClickListener(v -> {
            int hour = hourPicker.getValue();
            int minute = minutePicker.getValue();
            AlarmData alarm = new AlarmData(alarmList.getNewID(),hour,minute,true);

            alarmList.addNewAlarm(alarm);
            addNewAlarmToContainer(alarm);

            dialog.dismiss();
        });

        dialog.show();
    }

    private void addNewAlarmToContainer(AlarmData alarm) {
        LinearLayout alarmContainer = findViewById(R.id.alarmContainer);

        if (alarmContainer == null) {
            Toast.makeText(this, "Nie znaleziono alarmContainer", Toast.LENGTH_LONG).show();
            return;
        }

        View alarmView = getLayoutInflater()
                .inflate(R.layout.alarm_item, alarmContainer, false);

        TextView alarmTime = alarmView.findViewById(R.id.alarmTime);
        TextView alarmDescription = alarmView.findViewById(R.id.alarmDescription);

        String time = String.format("%02d:%02d", alarm.hour, alarm.minute);

        alarmTime.setText(time);
        alarmDescription.setText(String.format("Alarm_%d",alarm.id));

        Switch alarmSwitch = alarmView.findViewById(R.id.alarmSwitch);
        alarmSwitch.setChecked(alarm.enabled);
        alarmSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            alarm.enabled = isChecked;

            if (isChecked) {
                alarmList.setAlarm(alarm);
            } else {
                alarmList.unSetAlarm(alarm);
            }

        });

        ImageButton deleteAlam = alarmView.findViewById(R.id.deleteAlarm);
        deleteAlam.setOnClickListener(v -> {
            alarmList.removeAlarm(alarm);
            alarmContainer.removeView(alarmView);
        });

        alarmContainer.addView(alarmView);
    }
}