package com.example.tabbyclock.tabbyAlarmMenager;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;

public class AlarmService extends Service {

    private static final String CHANNEL_ID = "tabbyclock_alarm_channel";

    private MediaPlayer mediaPlayer;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }


    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        createNotificationChannel();

        // Obsługa przycisku wyłączenia alarmu.
        if (intent != null && "STOP".equals(intent.getAction())) {
            stopAlarm();
            return START_NOT_STICKY;
        }

        Intent activityIntent = new Intent(this, AlarmActivity.class);

        activityIntent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        PendingIntent fullScreenIntent = PendingIntent.getActivity(
                this,
                2001,
                activityIntent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        // Akcja wyłączająca alarm bez otwierania aplikacji.
        Intent stopIntent = new Intent(this, AlarmService.class);
        stopIntent.setAction("STOP");

        PendingIntent stopPendingIntent = PendingIntent.getService(
                this,
                2002,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(this, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this);
        }

        Notification notification = builder
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("TabbyClock — budzik")
                .setContentText("Czas wstać!")
                .setCategory(Notification.CATEGORY_ALARM)
                .setPriority(Notification.PRIORITY_MAX)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(fullScreenIntent)
                .setFullScreenIntent(fullScreenIntent, true)
                .addAction(
                        android.R.drawable.ic_menu_close_clear_cancel,
                        "WYŁĄCZ ALARM",
                        stopPendingIntent
                )
                .setOngoing(true)
                .build();

        startForeground(1, notification);

        startAlarmSound();

        return START_NOT_STICKY;
    }


    private void startAlarmSound() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            return;
        }

        try {
            Uri alarmUri = RingtoneManager.getDefaultUri(
                    RingtoneManager.TYPE_ALARM
            );

            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(
                        RingtoneManager.TYPE_RINGTONE
                );
            }

            if (alarmUri == null) {
                return;
            }

            mediaPlayer = new MediaPlayer();

            mediaPlayer.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(
                                    AudioAttributes.CONTENT_TYPE_SONIFICATION
                            )
                            .build()
            );

            mediaPlayer.setDataSource(this, alarmUri);
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
            mediaPlayer.start();

        } catch (Exception e) {
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer = null;
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Budzik TabbyClock",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Powiadomienia aktywnego budzika");
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

            // Dźwięk odtwarza MediaPlayer, a nie kanał powiadomień.
            channel.setSound(null, null);

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public void stopAlarm() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }

            mediaPlayer.release();
            mediaPlayer = null;
        }

        stopForeground(true);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }

            mediaPlayer.release();
            mediaPlayer = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}