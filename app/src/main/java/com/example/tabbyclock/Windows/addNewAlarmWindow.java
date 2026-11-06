package com.example.tabbyclock.Windows;

import android.app.AlertDialog;
import android.util.Log;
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
import com.example.tabbyclock.tabbyAlarmMenager.Alarm;

import java.util.Calendar;

public class addNewAlarmWindow {
    static private void initHourPicker(NumberPicker hourPicker, NumberPicker minutePicker) {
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

    private static void onClickAddNewAlarm(NumberPicker hourPicker, NumberPicker minutePicker, AlertDialog dialog, MainActivity activity) {
        int hour = hourPicker.getValue();
        int minute = minutePicker.getValue();

        activity.getAlarmList().addNewSingleAlarm(hour,minute);
        Log.d("TabbyClock_comment", "jd");

        dialog.dismiss();
    }
    private static void repeatingOnlyOne(MainActivity activity, LinearLayout layout){
        TextView text = new TextView(activity);
        text.setText("ALARM WŁĄCZY SIĘ TYLKO RAZ");
        text.setGravity(Gravity.CENTER);
        layout.addView(text);
    }
    private static void repeatingWeekly(MainActivity activity,LinearLayout layout){
        String[] weekDays = {"PON.", "WT.", "ŚR", "CZW", "PT", "SOB.", "NIEDZ."};
        for(String day:weekDays){
            Switch daySwich = new Switch(activity);
            daySwich.setText(day);
            layout.addView(daySwich);
        }
    }
    private static void initRepeatingSpinner(Spinner spinner,MainActivity activity,View view){

        String[] options = {
                "Tylko raz",
                "Wybrane dni tygodnia",
                "Regularnie",
                "Nieregularnie"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                activity,
                android.R.layout.simple_spinner_item,
                options
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);


        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(
                    AdapterView<?> parent,
                    View viewSelected,
                    int position,
                    long id
            ) {
                LinearLayout repeatingOptionsContainer = view.findViewById(R.id.repeatingOptionsContainer);
                repeatingOptionsContainer.removeAllViews();

                String selectedSound = parent.getItemAtPosition(position).toString();

                if (selectedSound.equals("Tylko raz")) {
                    repeatingOnlyOne(activity,repeatingOptionsContainer);
                }
                else if (selectedSound.equals("Wybrane dni tygodnia")) {
                    repeatingWeekly(activity,repeatingOptionsContainer);
                }
                else if (selectedSound.equals("Regularnie")) {
                }
                else if (selectedSound.equals("Nieregularnie")) {
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                LinearLayout repeatingOptionsContainer = view.findViewById(R.id.repeatingOptionsContainer);
                repeatingOptionsContainer.removeAllViews();
            }
        });
    }
    public static void initAddAlarmWindow(MainActivity activity) {
        View view = activity.getLayoutInflater()
                .inflate(R.layout.add_alarm_window, null);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .create();

        NumberPicker hourPicker = view.findViewById(R.id.hourPicker);
        NumberPicker minutePicker = view.findViewById(R.id.minutePicker);
        initHourPicker(hourPicker, minutePicker);

        Spinner repeatingSpinner = view.findViewById(R.id.alarmRepeatingSpinner);
        initRepeatingSpinner(repeatingSpinner,activity,view);

        Button acceptAlarmNewButton = view.findViewById(R.id.acceptNewAlarm);
        acceptAlarmNewButton.setOnClickListener(v -> {
            onClickAddNewAlarm(hourPicker, minutePicker, dialog,activity);
        });

        dialog.show();
    }

}
