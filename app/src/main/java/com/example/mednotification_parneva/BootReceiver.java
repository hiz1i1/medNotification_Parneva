package com.example.mednotification_parneva;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.example.mednotification_parneva.model.Intake;
import com.example.mednotification_parneva.model.Medicine;
import com.example.mednotification_parneva.network.AlarmUtils;
import com.example.mednotification_parneva.network.ApiService;
import com.example.mednotification_parneva.network.RetrofitClient;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BootReceiver extends BroadcastReceiver {

    private final SimpleDateFormat isoFormat =
            new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("BootReceiver", "BOOT_COMPLETED received");

        // Тут можно:
        // - сходить на бэкенд и взять все приёмы, которые ещё не приняты и в будущем
        // - пересоздать им будильники

        ApiService api = RetrofitClient.getApiService();
        api.getAllIntakes().enqueue(new Callback<List<Intake>>() {
            @Override
            public void onResponse(Call<List<Intake>> call, Response<List<Intake>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    long now = System.currentTimeMillis();
                    for (Intake intake : response.body()) {
                        if (intake.isTaken()) continue; // уже принят — не напоминаем

                        try {
                            long time = isoFormat.parse(intake.getScheduledAt()).getTime();
                            if (time > now) {
                                Medicine m = intake.getMedicine();
                                if (m != null) {
                                    AlarmUtils.scheduleIntakeAlarm(context, m, time);
                                }
                            }
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Intake>> call, Throwable t) {
                Log.e("BootReceiver", "Failed to reload intakes: " + t.getMessage());
            }
        });
    }
}
