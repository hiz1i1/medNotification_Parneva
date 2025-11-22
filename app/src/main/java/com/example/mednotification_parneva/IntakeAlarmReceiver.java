package com.example.mednotification_parneva;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.core.app.NotificationCompat;

public class IntakeAlarmReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "intake_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("IntakeAlarm", "onReceive CALLED");

        SharedPreferences prefs = context.getSharedPreferences("med_settings", Context.MODE_PRIVATE);
        boolean notificationsEnabled = prefs.getBoolean("notifications_enabled", true);

        // 🔴 Если выключено — вообще не показываем уведомление
        if (!notificationsEnabled) {
            Log.d("IntakeAlarm", "Уведомления отключены — уведомление НЕ показываем");
            return;
        }

        String medicineName = intent.getStringExtra("medicineName");
        String dosage = intent.getStringExtra("dosage");

        createNotificationChannel(context);

        Intent openIntent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_notification)
                .setContentTitle("Время принять лекарство")
                .setContentText(medicineName + " — " + dosage)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify((int) System.currentTimeMillis(), builder.build());
    }


    private void createNotificationChannel(Context context) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Напоминания о приёме лекарств",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Уведомления о запланированных приёмах лекарств");
            nm.createNotificationChannel(channel);
        }
    }
}
