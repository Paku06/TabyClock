package com.example.tabbyclock.gui;

import android.app.AlertDialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import com.example.tabbyclock.main.MainActivity;
import com.example.tabbyclock.R;
import com.example.tabbyclock.tabbyAlarmMenager.AlarmList;

import java.util.ArrayList;
import java.util.Calendar;

public class AddNewAlarmWindow {
    private final String SINGLE_ALARM_MESSAGE = "ALARM WŁĄCZY SIĘ TYLKO RAZ";
    private final String[] REAPITING_OPTIONS = {
            "Tylko raz",
            "Wybrane dni tygodnia",
            "Regularnie",
            "Nieregularnie"
    };
    final private String[] WEEK_DAYS = {"PON.", "WT.", "ŚR", "CZW", "PT", "SOB.", "NIEDZ."};
    private int repeatingMode;
    private NumberPicker hourPicker;
    private NumberPicker minutePicker;
    private Spinner repeatingSpinner;
    private View view;
    private AlertDialog dialog;
    private ArrayList<Switch> daysSwiches;
    private MainActivity context;
    private AlarmContainer alarmContainer;
    private void initHourPicker() {
        hourPicker = view.findViewById(R.id.hourPicker);
        minutePicker = view.findViewById(R.id.minutePicker);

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
    }

    private void onClickAddNewAlarm() {
        int hour = hourPicker.getValue();
        int minute = minutePicker.getValue();

        if(repeatingMode == AlarmList.ALARM_TYPE_SINGLE) {
            AlarmList.addNewSingleAlarm(hour, minute,alarmContainer);
        }
        else if(repeatingMode == AlarmList.ALARM_TYPE_WEEKLY){
            ArrayList<Integer> days = new ArrayList<>();
            for(int i=0;i<daysSwiches.size();i++) {
                if(daysSwiches.get(i).isChecked()){
                    days.add(i);
                }

            }

           AlarmList.addNewWeeklyAlarm(days,hour,minute,alarmContainer);
        }

        dialog.dismiss();
    }
    private void repeatingSingle(LinearLayout layout){
        repeatingMode = AlarmList.ALARM_TYPE_SINGLE;

        TextView text = new TextView(context);
        text.setText(SINGLE_ALARM_MESSAGE);
        text.setGravity(Gravity.CENTER);
        layout.addView(text);
    }
    private void repeatingWeekly(LinearLayout layout){
        repeatingMode = AlarmList.ALARM_TYPE_WEEKLY;
        daysSwiches = new ArrayList<>();

        for(String day: WEEK_DAYS){
            Switch daySwich = new Switch(context);

            daysSwiches.add(daySwich);

            daySwich.setText(day);
            layout.addView(daySwich);
        }
    }
    private void initRepeatingSpinner(){
        repeatingSpinner = view.findViewById(R.id.alarmRepeatingSpinner);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_spinner_item,
                REAPITING_OPTIONS
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        repeatingSpinner.setAdapter(adapter);


        repeatingSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(
                    AdapterView<?> parent,
                    View viewSelected,
                    int position,
                    long id
            ) {
                LinearLayout repeatingOptionsContainer = view.findViewById(R.id.repeatingOptionsContainer);
                repeatingOptionsContainer.removeAllViews();

                String selectedMode = parent.getItemAtPosition(position).toString();

                if (selectedMode.equals(REAPITING_OPTIONS[AlarmList.ALARM_TYPE_SINGLE])) {
                    repeatingSingle(repeatingOptionsContainer);
                }
                else if (selectedMode.equals(REAPITING_OPTIONS[AlarmList.ALARM_TYPE_WEEKLY])) {
                    repeatingWeekly(repeatingOptionsContainer);
                }
                else if (selectedMode.equals("Regularnie")) {
                }
                else if (selectedMode.equals("Nieregularnie")) {
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                LinearLayout repeatingOptionsContainer = view.findViewById(R.id.repeatingOptionsContainer);
                repeatingOptionsContainer.removeAllViews();
            }
        });
    }

    public void openWindow(){
        view = context.getLayoutInflater()
                .inflate(R.layout.add_alarm_window, null);

        dialog = new AlertDialog.Builder(context)
                .setView(view)
                .create();

        initHourPicker();

        initRepeatingSpinner();

        Button acceptAlarmNewButton = view.findViewById(R.id.acceptNewAlarm);
        acceptAlarmNewButton.setOnClickListener(v -> {
            onClickAddNewAlarm();
        });

        dialog.show();
    }
    public AddNewAlarmWindow(MainActivity context, AlarmContainer alarmContainer) {
        this.context = context;
        this.alarmContainer = alarmContainer;
    }

}
