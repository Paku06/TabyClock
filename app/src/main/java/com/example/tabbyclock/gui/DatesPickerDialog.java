package com.example.tabbyclock.gui;


import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.tabbyclock.time.Time;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;

public class DatesPickerDialog extends Dialog implements Iterable<Integer>{
    public static final String ACCEPT_TEXT = "zatwierdź";
    public static final String NEXT_MONTH_TEXT = "następny miesiąc";
    public static final String PREVIOUS_MONTH_TEXT = "poprzedni miesiąc";
    public static final int cellSize = 150;
    private GridLayout calenderLayout;
    private TextView monthText;
    private LinearLayout layout;
    private ArrayList<Integer> daysList;
    private int month;
    private int year;
    private boolean nameOptions;
    private EditText editName;

    public DatesPickerDialog(Context context) {
        super(context);
        nameOptions = false;

        init();
    }

    public DatesPickerDialog(Context context, boolean nameOptions){
        super(context);
        this.nameOptions = nameOptions;

        init();
    }

    public ArrayList<Integer> getDaysList(){
        daysList.sort(new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
                return Integer.compare(o1,o2);
            }
        });

        return daysList;
    }

    private void refreshCalender(){
        calenderLayout.removeAllViews();

        monthText.setText(Time.MONTHS[month]);

        for(int i=0;i<Time.DAYS_IN_WEEK;i++){
            calenderLayout.addView(new DayOfWeekCell(getContext(),i));
        }

        int numberOfCells = 0;

        int firstDayInMonth = Time.getFirstDayOfMonth(year,month);
        for(int i=0; i < Time.getFirstDayOfMonthWeekly(year,month);i++){
            calenderLayout.addView(new Cell(getContext()));
            numberOfCells ++;
        }

        for(int i = 0; i < Time.getDaysInMonth(year,month); i++){
            calenderLayout.addView(new DateCell(getContext(),firstDayInMonth + i, i + 1));
            numberOfCells ++;
        }

        while(numberOfCells != 6*7){
            numberOfCells ++;
            calenderLayout.addView(new Cell(getContext()));
        }
    }

    public void restartMonthAndYear(){
        month = Time.getCurrentMonth();
        year = Time.getCurrentYear();
        refreshCalender();
    }
    private void init(){
        daysList = new ArrayList<>();

        layout = new LinearLayout(getContext());
        calenderLayout = new GridLayout(getContext());
        Button dismissButton = new Button(getContext());
        Button nextMonthButton = new Button(getContext());
        Button previousMonthButton = new Button(getContext());
        monthText = new TextView(getContext());

        monthText.setTextSize(cellSize/3);
        monthText.setGravity(Gravity.CENTER_HORIZONTAL);
        monthText.setPadding(10,10,10,10);

        dismissButton.setText(ACCEPT_TEXT);
        dismissButton.setOnClickListener(v -> {
            dismiss();
        });

        nextMonthButton.setText(NEXT_MONTH_TEXT);
        nextMonthButton.setOnClickListener(v -> {
            month++;
            if(month == 12){
                month = 0;
                year ++;
            }
            refreshCalender();
        });

        previousMonthButton.setText(PREVIOUS_MONTH_TEXT);
        previousMonthButton.setOnClickListener(v -> {
            if (!(month == Time.getCurrentMonth() && year == Time.getCurrentYear())) {
                month--;
                if (month == -1) {
                    month = 11;
                    year--;
                }
                refreshCalender();
            }
        });

        calenderLayout.setColumnCount(Time.DAYS_IN_WEEK);


        layout.setOrientation(LinearLayout.VERTICAL);

        if(nameOptions) {
            editName = new EditText(getContext());
            editName.setText("nowa grupa");
            layout.addView(editName);
        }

        layout.addView(previousMonthButton);
        layout.addView(monthText);
        layout.addView(calenderLayout);
        layout.addView(nextMonthButton);
        layout.addView(dismissButton);
    }

    public  void addDays(ArrayList<Integer> daysList){
        for(Integer i:daysList){
            boolean contain = false;
            for(Integer j:this.daysList){
                if(i.equals(j)){
                    contain = true;
                }
            }

            if(!contain){
                this.daysList.add(i);
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        restartMonthAndYear();
        refreshCalender();

        setContentView(layout);
    }

    @NonNull
    @Override
    public Iterator<Integer> iterator() {
        return daysList.iterator();
    }

    public boolean isEmpty(){
        return daysList.isEmpty();
    }

    public String getName(){
        if(nameOptions){
            String name = editName.getText().toString();

            if(name.equals("") || name.equals("+")){
                return new String("nowa grupa");
            }

            return name;
        }
        else{
            return null;
        }
    }

    private class Cell extends androidx.appcompat.widget.AppCompatButton{
        public Cell(Context context){
            super(context);
            init();
        }

        private void init(){
            setGravity(Gravity.CENTER);

            GradientDrawable shape = new GradientDrawable();
            shape.setColor(Color.rgb(200,200,200));
            shape.setCornerRadius(30);

            setBackground(shape);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();

            params.width = cellSize;
            params.height = cellSize;
            params.setMargins(5, 5, 5, 5);

            setLayoutParams(params);
        }
    }
    private class DateCell extends Cell{
        private int dayOfMonth;
        private boolean selected;
        Integer day;

        public DateCell(Context context, Integer day, int dayOfMonth) {
            super(context);
            this.day = day;
            this.dayOfMonth = dayOfMonth;
            this.selected = daysList.contains(day);

            init();
        }

        private void init(){
            setSelected(daysList.contains(day));
            setText(Integer.toString(dayOfMonth));

            if(Time.getCurrentDay() > day){
                GradientDrawable shape = new GradientDrawable();
                shape.setCornerRadius(30);
                shape.setColor(Color.rgb(210,190,190));

                setBackground(shape);
            }

            setOnClickListener(v -> {
                setSelected(!selected);
            });
        }

        public void setSelected(boolean selected){
            if(Time.getCurrentDay() > day){
                return;
            }

            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(30);

            if(!selected){
                shape.setColor(Color.GRAY);

                if(this.selected) {
                    daysList.remove(day);
                }
            }
            else{
                shape.setColor(Color.rgb(0,100,0));

                if(!this.selected){
                    daysList.add(day);
                }
            }
            setBackground(shape);

            this.selected = selected;
        }
    }

    private class DayOfWeekCell extends Cell{

        public DayOfWeekCell(Context context,int dayOfWeek) {
            super(context);

            setText(Time.WEEK_DAYS_NAMES[dayOfWeek]);

            GradientDrawable shape = new GradientDrawable();
            shape.setColor(Color.DKGRAY);

            setBackground(shape);
        }
    }


}
