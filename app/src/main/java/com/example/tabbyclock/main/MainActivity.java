package com.example.tabbyclock.main;

import android.Manifest;
import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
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

        alarmContainer = findViewById(R.id.alarmContainer);


        initAddAlarmButtons();
        IrregularAlarmGroupList.init(this);
        AlarmList.init(this);
        for(Alarm alarm: AlarmList.getList()){
            alarmContainer.addNewAlarmToContainer(alarm);
        }

        checkAlarmPermissions();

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

    private void checkAlarmPermissions() {

        // 1. POWIADOMIENIA
        if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) {

            new AlertDialog.Builder(this)
                    .setTitle("Włącz powiadomienia!")
                    .setMessage("Aplikacja wymaga włączonych powiadomień, aby alarmy działały poprawnie. Włącz powiadomienia w ustawieniach aplikacji.")
                    .setPositiveButton("USTAWIENIA", (d, w) -> {

                        Intent intent = new Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                        );

                        intent.setData(Uri.parse("package:" + getPackageName()));

                        startActivity(intent);
                    })
                    .setNegativeButton("ANULUJ", null)
                    .setCancelable(false)
                    .show();

            return;
        }

        // 2. DOKŁADNE ALARMY
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            AlarmManager alarmManager =
                    (AlarmManager) getSystemService(Context.ALARM_SERVICE);

            if (!alarmManager.canScheduleExactAlarms()) {

                new AlertDialog.Builder(this)
                        .setTitle("Włącz dokładne alarmy")
                        .setMessage("Aby alarmy uruchamiały się o wyznaczonej godzinie, musisz zezwolić aplikacji na ustawianie dokładnych alarmów.")
                        .setPositiveButton("USTAWIENIA", (d, w) -> {

                            Intent intent = new Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:" + getPackageName())
                            );

                            startActivity(intent);
                        })
                        .setNegativeButton("ANULUJ", null)
                        .show();

                return;
            }
        }

        // 3. OPTYMALIZACJA BATERII
        PowerManager powerManager =
                (PowerManager) getSystemService(Context.POWER_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                !powerManager.isIgnoringBatteryOptimizations(getPackageName())) {

            new AlertDialog.Builder(this)
                    .setTitle("Optymalizacja baterii")
                    .setMessage("System może ograniczać działanie alarmów w tle. Zalecamy wyłączenie optymalizacji baterii dla tej aplikacji.")
                    .setPositiveButton("USTAWIENIA", (d, w) -> {

                        Intent intent = new Intent(
                                Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                        );

                        startActivity(intent);
                    })
                    .setNegativeButton("POMIŃ", null)
                    .show();

            return;
        }

        /*// WSZYSTKO GOTOWE
        Toast.makeText(
                this,
                "Uprawnienia do alarmów są poprawnie skonfigurowane!",
                Toast.LENGTH_LONG
        ).show();*/
    }

    @Override
    protected void onResume() {
        super.onResume();

        checkAlarmPermissions();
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