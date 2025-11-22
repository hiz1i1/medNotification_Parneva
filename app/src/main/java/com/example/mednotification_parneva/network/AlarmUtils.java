package com.example.mednotification_parneva.network;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.mednotification_parneva.IntakeAlarmReceiver;
import com.example.mednotification_parneva.model.Medicine;

public class AlarmUtils {

    public static void scheduleIntakeAlarm(Context context, Medicine medicine, long triggerAtMillis) {
        SharedPreferences prefs = context.getSharedPreferences("med_settings", Context.MODE_PRIVATE);
        boolean notificationsEnabled = prefs.getBoolean("notifications_enabled", true);
        if (!notificationsEnabled) {
            Log.d("IntakeAlarm", "Notifications disabled -> skip scheduling");
            return;
        }

        Intent intent = new Intent(context, IntakeAlarmReceiver.class);
        intent.putExtra("medicineName", medicine.getName());
        intent.putExtra("dosage", medicine.getDosage());

        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            am.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
        }
    }
}

