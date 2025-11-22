package com.example.mednotification_parneva;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mednotification_parneva.model.Medicine;
import com.example.mednotification_parneva.network.ApiService;
import com.example.mednotification_parneva.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddMedicineActivity extends AppCompatActivity {

    private EditText etMedName;
    private EditText etMedDosage;
    private EditText etMedForm;
    private Switch swActive;
    private Button btnSaveMed;
    private Button btnCancel;

    private ApiService api;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        api = RetrofitClient.getApiService();

        etMedName   = findViewById(R.id.etMedName);
        etMedDosage = findViewById(R.id.etMedDosage);
        etMedForm   = findViewById(R.id.etMedForm);
        swActive    = findViewById(R.id.swActive);
        btnSaveMed  = findViewById(R.id.btnSaveIntake);
        btnCancel = findViewById(R.id.btnCancel);

        btnSaveMed.setOnClickListener(v -> saveMedicine());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveMedicine() {
        String name   = etMedName.getText().toString().trim();
        String dosage = etMedDosage.getText().toString().trim();
        String form   = etMedForm.getText().toString().trim();
        boolean active = swActive.isChecked();

        if (name.isEmpty()) {
            Toast.makeText(this, "Введите название", Toast.LENGTH_SHORT).show();
            return;
        }

        Medicine medicine = new Medicine();
        medicine.setName(name);
        medicine.setDosage(dosage);
        medicine.setFormType(form);
        medicine.setActive(active);

        api.createMedicine(medicine).enqueue(new Callback<Medicine>() {
            @Override
            public void onResponse(Call<Medicine> call, Response<Medicine> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(AddMedicineActivity.this,
                            "Лекарство сохранено", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddMedicineActivity.this,
                            "Ошибка сохранения", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Medicine> call, Throwable t) {
                Toast.makeText(AddMedicineActivity.this,
                        "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
