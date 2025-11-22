package com.example.mednotification_parneva.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mednotification_parneva.R;
import com.example.mednotification_parneva.model.CreateIntakeRequest;
import com.example.mednotification_parneva.model.Intake;
import com.example.mednotification_parneva.model.Medicine;
import com.example.mednotification_parneva.network.ApiService;
import com.example.mednotification_parneva.network.RetrofitClient;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditIntakeActivity extends AppCompatActivity {

    private Spinner spinnerMedicine;
    private TextView tvDate, tvTime;
    private Button btnPickDate, btnPickTime, btnSaveIntake, btnCancelIntake;

    private ApiService api;
    private List<Medicine> medicines = new ArrayList<>();
    private Long selectedMedId;
    private Long intakeId;

    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat isoFormat =
            new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_intake);

        api = RetrofitClient.getApiService();
        intakeId = getIntent().getLongExtra("INTAKE_ID", -1L);

        spinnerMedicine = findViewById(R.id.spinnerMedicine);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnPickTime = findViewById(R.id.btnPickTime);
        btnSaveIntake = findViewById(R.id.btnSaveIntake);
        btnCancelIntake = findViewById(R.id.btnCancelIntake);

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnPickTime.setOnClickListener(v -> showTimePicker());
        btnSaveIntake.setOnClickListener(v -> save());
        btnCancelIntake.setOnClickListener(v -> finish());

        loadMedicines();
    }

    /** Загрузка списка лекарств, а потом – данных приёма */
    private void loadMedicines() {
        api.getMedicines().enqueue(new Callback<List<Medicine>>() {
            @Override
            public void onResponse(Call<List<Medicine>> call, Response<List<Medicine>> response) {
                medicines = response.body();
                if (medicines == null || medicines.isEmpty()) {
                    Toast.makeText(EditIntakeActivity.this,
                            "Не удалось загрузить лекарства", Toast.LENGTH_SHORT).show();
                    return;
                }

                List<String> names = new ArrayList<>();
                for (Medicine m : medicines) {
                    names.add(m.getName());
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        EditIntakeActivity.this,
                        android.R.layout.simple_spinner_item,
                        names
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerMedicine.setAdapter(adapter);

                spinnerMedicine.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                        selectedMedId = medicines.get(pos).getId();
                    }

                    @Override public void onNothingSelected(AdapterView<?> parent) {}
                });

                // когда лекарства уже есть – загружаем сам приём и выставляем всё
                loadIntake();
            }

            @Override
            public void onFailure(Call<List<Medicine>> call, Throwable t) {
                Toast.makeText(EditIntakeActivity.this,
                        "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Загрузка текущего приёма по ID */
    private void loadIntake() {
        if (intakeId == null || intakeId < 0) return;

        api.getIntake(intakeId).enqueue(new Callback<Intake>() {
            @Override
            public void onResponse(Call<Intake> call, Response<Intake> response) {
                Intake i = response.body();
                if (i == null) return;

                String scheduledAt = i.getScheduledAt(); // формат типа 2025-11-18T22:12:00
                if (scheduledAt != null) {
                    try {
                        calendar.setTime(isoFormat.parse(scheduledAt));
                    } catch (ParseException e) {
                        // если вдруг формат другой – просто не трогаем календарь
                    }

                    // Заполняем текстовые поля (можно в любом формате, тебе как удобнее)
                    String dateStr = scheduledAt.substring(0, 10);   // yyyy-MM-dd
                    String timeStr = scheduledAt.substring(11, 16);  // HH:mm
                    tvDate.setText(dateStr);
                    tvTime.setText(timeStr);
                }

                // Выставляем нужное лекарство в спиннере
                if (medicines != null && i.getMedicine() != null) {
                    Long medId = i.getMedicine().getId();
                    for (int idx = 0; idx < medicines.size(); idx++) {
                        if (medicines.get(idx).getId().equals(medId)) {
                            spinnerMedicine.setSelection(idx);
                            selectedMedId = medId;
                            break;
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<Intake> call, Throwable t) { }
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
                    tvDate.setText(String.format(Locale.getDefault(),
                            "%04d-%02d-%02d", y, m + 1, d));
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
                    tvTime.setText(String.format(Locale.getDefault(),
                            "%02d:%02d", h, m));
                },
                hour, minute, true
        );
        dialog.show();
    }

    /** Сохранение изменений приёма */
    private void save() {
        if (selectedMedId == null) {
            Toast.makeText(this, "Выберите лекарство", Toast.LENGTH_SHORT).show();
            return;
        }

        String scheduledAt = isoFormat.format(calendar.getTime());

        CreateIntakeRequest req = new CreateIntakeRequest();
        req.setMedicineId(selectedMedId);
        req.setScheduledAt(scheduledAt);

        api.updateIntake(intakeId, req).enqueue(new Callback<Intake>() {
            @Override
            public void onResponse(Call<Intake> call, Response<Intake> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EditIntakeActivity.this,
                            "Сохранено", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EditIntakeActivity.this,
                            "Ошибка сохранения", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Intake> call, Throwable t) {
                Toast.makeText(EditIntakeActivity.this,
                        "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
