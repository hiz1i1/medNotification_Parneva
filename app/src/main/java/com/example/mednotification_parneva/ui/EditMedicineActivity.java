package com.example.mednotification_parneva.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mednotification_parneva.MainActivity;
import com.example.mednotification_parneva.R;
import com.example.mednotification_parneva.model.Medicine;
import com.example.mednotification_parneva.network.ApiService;
import com.example.mednotification_parneva.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditMedicineActivity extends AppCompatActivity {

    private EditText etName, etDosage, etForm;
    private Switch swActive;
    private Button btnSave;
    private Button btnCancel;

    private Long medId;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_medicine);

        api = RetrofitClient.getApiService();
        medId = getIntent().getLongExtra("MEDICINE_ID", -1);

        etName = findViewById(R.id.etMedName);
        etDosage = findViewById(R.id.etMedDosage);
        etForm = findViewById(R.id.etMedForm);
        swActive = findViewById(R.id.swActive);
        btnSave = findViewById(R.id.btnSaveIntake);
        btnCancel= findViewById(R.id.btnCancel);


        loadMedicine();

        btnSave.setOnClickListener(v -> save());
        btnCancel.setOnClickListener(v -> finish());

    }

    private void loadMedicine() {
        api.getMedicine(medId).enqueue(new Callback<Medicine>() {
            @Override
            public void onResponse(Call<Medicine> call, Response<Medicine> response) {
                if (!response.isSuccessful() || response.body() == null) return;

                Medicine m = response.body();
                etName.setText(m.getName());
                etDosage.setText(m.getDosage());
                etForm.setText(m.getFormType());
                swActive.setChecked(m.isActive());
            }

            @Override
            public void onFailure(Call<Medicine> call, Throwable t) {
                Toast.makeText(EditMedicineActivity.this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void save() {
        Medicine m = new Medicine();
        m.setId(medId);
        m.setName(etName.getText().toString());
        m.setDosage(etDosage.getText().toString());
        m.setFormType(etForm.getText().toString());
        m.setActive(swActive.isChecked());

        api.updateMedicine(medId, m).enqueue(new Callback<Medicine>() {
            @Override
            public void onResponse(Call<Medicine> call, Response<Medicine> response) {
                Toast.makeText(EditMedicineActivity.this, "Сохранено", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<Medicine> call, Throwable t) {
                Toast.makeText(EditMedicineActivity.this, "Ошибка сохранения", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
