package com.example.tabbyclock.gui;


import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import com.example.tabbyclock.time.Time;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;

public class DatesPicker extends Dialog implements Iterable<Integer>{
    public static final int NumberOfRow = 5;
    public static final int cellSize = 150;
    private GridLayout calenderLayout;
    private LinearLayout layout;
    private ArrayList<Integer> daysList;
    private int month;
    private int year;
    public DatesPicker(Context context) {
        super(context);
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

        for(int i=0;i<Time.DAYS_IN_WEEK;i++){
            calenderLayout.addView(new DayOfWeekCell(getContext(),i));
        }

        int numberOfCells = 0;

        int firstDayInMonth = Time.getFirstDayOfMonth(year,month);
        for(int i=0; i < Time.getFirstDayOfMonthWeekly(year,month);i++){
            calenderLayout.addView(new Cell(getContext()));
            numberOfCells ++;
        }

        for(int i = 0; i < Time.DAYS_IN_MONTHS[month]; i++){
            calenderLayout.addView(new DateCell(getContext(),firstDayInMonth + i, i + 1));
            numberOfCells ++;
        }

        while(numberOfCells%Time.DAYS_IN_WEEK!=0){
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


        dismissButton.setText("zaakceptuj");
        dismissButton.setOnClickListener(v -> {
            dismiss();
        });

        nextMonthButton.setText("następny miesiąc");
        nextMonthButton.setOnClickListener(v -> {
            month++;
            if(month == 12){
                month = 0;
                year ++;
            }
            refreshCalender();
        });

        previousMonthButton.setText("poprzedni miesiąc");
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

        layout.addView(previousMonthButton);
        layout.addView(calenderLayout);
        layout.addView(nextMonthButton);
        layout.addView(dismissButton);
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

    private class Cell extends androidx.appcompat.widget.AppCompatButton{
        public Cell(Context context){
            super(context);
            init();
        }

        private void init(){
            setGravity(Gravity.CENTER);

            GradientDrawable shape = new GradientDrawable();
            shape.setColor(Color.GRAY);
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

            setOnClickListener(v -> {
                setSelected(!selected);
            });
        }

        public void setSelected(boolean selected){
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
