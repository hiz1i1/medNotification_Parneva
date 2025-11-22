package com.example.mednotification_parneva;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mednotification_parneva.model.CreateIntakeRequest;
import com.example.mednotification_parneva.model.Medicine;
import com.example.mednotification_parneva.model.Intake;
import com.example.mednotification_parneva.network.AlarmUtils;
import com.example.mednotification_parneva.network.ApiService;
import com.example.mednotification_parneva.network.RetrofitClient;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddIntakeActivity extends AppCompatActivity {

    private Spinner spinnerMedicine;
    private TextView tvDate;
    private TextView tvTime;
    private Button btnPickDate;
    private Button btnPickTime;
    private Button btnSaveIntake;
    private Button btnCancelIntake;

    private ApiService api;
    private List<Medicine> medicines = new ArrayList<>();
    private ArrayAdapter<String> medicinesAdapter;
    private Calendar calendar = Calendar.getInstance();
    private static final String KEY_CALENDAR_TIME = "calendar_time";
    private static final String KEY_SELECTED_MED_POS = "selected_med_pos";

    private int pendingSelectedMedPos = -1;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_intake);

        api = RetrofitClient.getApiService();

        spinnerMedicine = findViewById(R.id.spinnerMedicine);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnPickTime = findViewById(R.id.btnPickTime);
        btnSaveIntake = findViewById(R.id.btnSaveIntake);
        btnCancelIntake = findViewById(R.id.btnCancelIntake);

        // 🔽 восстановление календаря
        if (savedInstanceState != null) {
            long time = savedInstanceState.getLong(KEY_CALENDAR_TIME, -1L);
            if (time > 0) {
                calendar.setTimeInMillis(time);

                // и можно заново проставить текст в tvDate/tvTime на всякий случай
                tvDate.setText(String.format(
                        Locale.getDefault(), "%02d.%02d.%04d",
                        calendar.get(Calendar.DAY_OF_MONTH),
                        calendar.get(Calendar.MONTH) + 1,
                        calendar.get(Calendar.YEAR)
                ));
                tvTime.setText(String.format(
                        Locale.getDefault(), "%02d:%02d",
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE)
                ));
            }
            pendingSelectedMedPos = savedInstanceState.getInt(KEY_SELECTED_MED_POS, -1);
        }

        medicinesAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new ArrayList<>()
        );
        medicinesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMedicine.setAdapter(medicinesAdapter);

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnPickTime.setOnClickListener(v -> showTimePicker());
        btnSaveIntake.setOnClickListener(v -> saveIntake());

        btnCancelIntake.setOnClickListener(v -> finish());

        loadMedicines();
    }

    private void loadMedicines() {
        api.getMedicines().enqueue(new Callback<List<Medicine>>() {
            @Override
            public void onResponse(Call<List<Medicine>> call, Response<List<Medicine>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    medicines = response.body();
                    List<String> names = new ArrayList<>();
                    for (Medicine m : medicines) {
                        names.add(m.getName());
                    }
                    medicinesAdapter.clear();
                    medicinesAdapter.addAll(names);
                    medicinesAdapter.notifyDataSetChanged();

                    // 🔽 если у нас была сохранённая позиция — выставляем её
                    if (pendingSelectedMedPos >= 0 && pendingSelectedMedPos < medicines.size()) {
                        spinnerMedicine.setSelection(pendingSelectedMedPos);
                    }

                } else {
                    Toast.makeText(AddIntakeActivity.this, "Не удалось загрузить лекарства", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Medicine>> call, Throwable t) {
                Toast.makeText(AddIntakeActivity.this, "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void showDatePicker() {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    calendar.set(Calendar.YEAR, y);
                    calendar.set(Calendar.MONTH, m);
                    calendar.set(Calendar.DAY_OF_MONTH, d);
                    tvDate.setText(String.format(Locale.getDefault(), "%02d.%02d.%04d", d, m + 1, y));
                },
                year, month, day
        );
        dialog.show();
    }

    private void showTimePicker() {
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, h, m) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, h);
                    calendar.set(Calendar.MINUTE, m);
                    calendar.set(Calendar.SECOND, 0);
                    tvTime.setText(String.format(Locale.getDefault(), "%02d:%02d", h, m));
                },
                hour, minute, true
        );
        dialog.show();
    }

    private void saveIntake() {
        int selectedIndex = spinnerMedicine.getSelectedItemPosition();
        if (selectedIndex == -1 || medicines.isEmpty()) {
            Toast.makeText(this, "Выберите лекарство", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tvDate.getText().toString().startsWith("Дата не")) {
            Toast.makeText(this, "Выберите дату", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tvTime.getText().toString().startsWith("Время не")) {
            Toast.makeText(this, "Выберите время", Toast.LENGTH_SHORT).show();
            return;
        }

        Medicine selected = medicines.get(selectedIndex);

        // Форматируем дату/время как ISO для backend'а
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        String scheduledAt = sdf.format(calendar.getTime());

        CreateIntakeRequest request = new CreateIntakeRequest();
        request.setMedicineId(selected.getId());
        request.setScheduledAt(scheduledAt);

        api.createIntake(request).enqueue(new Callback<Intake>() {
            @Override
            public void onResponse(Call<Intake> call, Response<Intake> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(AddIntakeActivity.this,
                            "Приём сохранён", Toast.LENGTH_SHORT).show();

                    // ВАЖНО: всегда ставим будильник
                    scheduleAlarm(selected);

                    finish();
                } else {
                    Toast.makeText(AddIntakeActivity.this,
                            "Ошибка сохранения", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Intake> call, Throwable t) {
                Toast.makeText(AddIntakeActivity.this,
                        "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(KEY_CALENDAR_TIME, calendar.getTimeInMillis());

        // 🔽 сохраняем текущую позицию выбранного лекарства
        if (spinnerMedicine != null) {
            int pos = spinnerMedicine.getSelectedItemPosition();
            outState.putInt(KEY_SELECTED_MED_POS, pos);
        }
    }



    private void scheduleAlarm(Medicine medicine) {
        long triggerAtMillis = calendar.getTimeInMillis();
        if (triggerAtMillis < System.currentTimeMillis()) {
            triggerAtMillis += 24 * 60 * 60 * 1000;
        }
        AlarmUtils.scheduleIntakeAlarm(this, medicine, triggerAtMillis);
    }



}
