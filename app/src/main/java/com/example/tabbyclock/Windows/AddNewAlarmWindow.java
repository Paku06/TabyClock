package com.example.tabbyclock.Windows;

import android.app.AlertDialog;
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

import java.util.ArrayList;
import java.util.Calendar;

public class AddNewAlarmWindow {
    final private static String[] repeatingOptions = {
            "Tylko raz",
            "Wybrane dni tygodnia",
            "Regularnie",
            "Nieregularnie"
    };
    final private static String[] WEEK_DAYS = {"PON.", "WT.", "ŚR", "CZW", "PT", "SOB.", "NIEDZ."};
    final private static int MODE_ONE_ONLY = 0;
    final private static int MODE_WEEKLY = 1;
    private static int repeatingMode;
    private static NumberPicker hourPicker;
    private static NumberPicker minutePicker;
    private static Spinner repeatingSpinner;
    private static View view;
    private static AlertDialog dialog;
    private static ArrayList<Switch> daysSwiches;
    static private void initHourPicker() {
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

    private static void onClickAddNewAlarm() {
        int hour = hourPicker.getValue();
        int minute = minutePicker.getValue();

        if(repeatingMode == MODE_ONE_ONLY) {
            MainActivity.mainActivity.getAlarmList().addNewSingleAlarm(hour, minute);
        }
        else if(repeatingMode == MODE_WEEKLY){
            ArrayList<Integer> days = new ArrayList<>();
            for(int i=0;i<daysSwiches.size();i++) {
                if(daysSwiches.get(i).isChecked()){
                    days.add(i);
                }

            }

            MainActivity.mainActivity.getAlarmList().addNewWeeklyAlarm(days,hour,minute);
        }

        dialog.dismiss();
    }
    private static void repeatingOnlyOne(MainActivity activity, LinearLayout layout){
        repeatingMode = MODE_ONE_ONLY;

        TextView text = new TextView(activity);
        text.setText("ALARM WŁĄCZY SIĘ TYLKO RAZ");
        text.setGravity(Gravity.CENTER);
        layout.addView(text);
    }
    private static void repeatingWeekly(MainActivity activity,LinearLayout layout){
        repeatingMode = MODE_WEEKLY;
        daysSwiches = new ArrayList<>();

        for(String day: WEEK_DAYS){
            Switch daySwich = new Switch(activity);

            daysSwiches.add(daySwich);

            daySwich.setText(day);
            layout.addView(daySwich);
        }
    }
    private static void initRepeatingSpinner(){
        repeatingSpinner = view.findViewById(R.id.alarmRepeatingSpinner);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                MainActivity.mainActivity,
                android.R.layout.simple_spinner_item,
                repeatingOptions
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

                if (selectedMode.equals(repeatingOptions[MODE_ONE_ONLY])) {
                    repeatingOnlyOne(MainActivity.mainActivity,repeatingOptionsContainer);
                }
                else if (selectedMode.equals(repeatingOptions[MODE_WEEKLY])) {
                    repeatingWeekly(MainActivity.mainActivity,repeatingOptionsContainer);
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
    public static void initAddAlarmWindow() {
        view = MainActivity.mainActivity.getLayoutInflater()
                .inflate(R.layout.add_alarm_window, null);

        dialog = new AlertDialog.Builder(MainActivity.mainActivity)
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

}
