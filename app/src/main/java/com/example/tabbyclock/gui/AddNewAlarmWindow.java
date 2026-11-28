package com.example.tabbyclock.gui;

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
import com.example.tabbyclock.tabbyAlarmMenager.AlarmList;
import com.example.tabbyclock.time.Time;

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
    private int repeatingMode;
    private NumberPicker hourPicker;
    private NumberPicker minutePicker;
    private Spinner repeatingSpinner;
    private View view;
    private AlertDialog dialog;
    private ArrayList<Switch> daysSwiches;
    private MainActivity context;
    private AlarmContainer alarmContainer;
    private NumberPicker modPicker;
    private NumberPicker gapPicker;
    private DatesPicker datesPicker;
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
        else if(repeatingMode == AlarmList.ALARM_TYPE_REGULAR){
            int shift = modPicker.getValue();
            int gap = gapPicker.getValue();

            Log.d("TabbyClock_comment","Regular alarm ready to add to alarm list");

            AlarmList.addNewRegularAlarm(hour,minute,gap,shift,alarmContainer);
        }
        else if(repeatingMode == AlarmList.ALARM_TYPE_IRREGULAR){
            ArrayList<Integer> dayList = datesPicker.getDaysList();

            AlarmList.addNewIrregularAlarm(dayList,hour,minute,alarmContainer);
        }

        dialog.dismiss();
    }
    private void repeatingSingle(LinearLayout layout){
        repeatingMode = AlarmList.ALARM_TYPE_SINGLE;

        layout.setOrientation(LinearLayout.VERTICAL);

        TextView text = new TextView(context);
        text.setText(SINGLE_ALARM_MESSAGE);
        text.setGravity(Gravity.CENTER);
        layout.addView(text);
    }
    private void repeatingWeekly(LinearLayout layout){
        repeatingMode = AlarmList.ALARM_TYPE_WEEKLY;

        layout.setOrientation(LinearLayout.VERTICAL);

        daysSwiches = new ArrayList<>();

        for(String day: Time.WEEK_DAYS_NAMES){
            Switch daySwich = new Switch(context);

            daysSwiches.add(daySwich);

            daySwich.setText(day);
            layout.addView(daySwich);
        }
    }

    private void repeatingIrregular(LinearLayout layout) {
        repeatingMode = AlarmList.ALARM_TYPE_IRREGULAR;

        datesPicker = new DatesPicker(context);

        TextView text = new TextView(context);
        text.setText("nie wybrano dat");

        Button selectDatesButton = new Button(context);
        selectDatesButton.setText("Wybierz daty");

        selectDatesButton.setOnClickListener(v -> {
            datesPicker.restartMonthAndYear();
            datesPicker.show();
        });

        datesPicker.setOnDismissListener(v -> {
            if(datesPicker.isEmpty()){
                text.setText("nie wybrano dat");
            }
            else{
                text.setText("");
                int ind = 0;
                for(Integer day:datesPicker){
                    text.setText(text.getText() + day.toString() + " ");
                    ind ++;
                }
            }
        });

        layout.addView(text);
        layout.addView(selectDatesButton);
    }

    private void repeatingRegular(LinearLayout layout) {
        repeatingMode = AlarmList.ALARM_TYPE_REGULAR;

        LinearLayout modLayout = new LinearLayout(context);
        LinearLayout gapLayout = new LinearLayout(context);

        modLayout.setOrientation(LinearLayout.VERTICAL);
        gapLayout.setOrientation(LinearLayout.VERTICAL);
        modLayout.setGravity(Gravity.CENTER);
        gapLayout.setGravity(Gravity.CENTER);
        gapLayout.setPadding(50,10,50,10);
        modLayout.setPadding(50,10,50,10);

        gapPicker = new NumberPicker(context);
        modPicker = new NumberPicker(context);

        gapPicker.setMinValue(1);
        gapPicker.setMaxValue(99);

        modPicker.setMaxValue(0);
        modPicker.setMaxValue(99);

        modPicker.setFormatter(value -> String.format("%02d", value));
        gapPicker.setFormatter(value -> String.format("%02d", value));

        TextView modText = new TextView(context);
        TextView gapText = new TextView(context);

        modText.setText("przesunięcie");
        gapText.setText("dni odstępu");

        modLayout.addView(modText);
        modLayout.addView(modPicker);
        gapLayout.addView(gapText);
        gapLayout.addView(gapPicker);

        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER);

        layout.addView(modLayout);
        layout.addView(gapLayout);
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
                else if (selectedMode.equals(REAPITING_OPTIONS[AlarmList.ALARM_TYPE_REGULAR])) {
                    repeatingRegular(repeatingOptionsContainer);
                }
                else if (selectedMode.equals(REAPITING_OPTIONS[AlarmList.ALARM_TYPE_IRREGULAR])) {
                    repeatingIrregular(repeatingOptionsContainer);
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
