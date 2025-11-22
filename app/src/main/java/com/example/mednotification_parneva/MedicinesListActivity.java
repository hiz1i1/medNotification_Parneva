package com.example.mednotification_parneva;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mednotification_parneva.model.Medicine;
import com.example.mednotification_parneva.network.ApiService;
import com.example.mednotification_parneva.network.RetrofitClient;
import com.example.mednotification_parneva.ui.MedicinesAdapter;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedicinesListActivity extends AppCompatActivity {

    private MedicinesAdapter adapter;
    private ApiService api;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicines_list);

        api = RetrofitClient.getApiService();

        RecyclerView rv = findViewById(R.id.rvMedicines);
        adapter = new MedicinesAdapter();
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        Button btnCreate = findViewById(R.id.btnCreateMedicineFromList);
        Button btnBack = findViewById(R.id.btnBackFromMedicines);

        btnCreate.setOnClickListener(v ->
                startActivity(new Intent(MedicinesListActivity.this, AddMedicineActivity.class)));

        btnBack.setOnClickListener(v -> finish());


        loadMedicines();
    }

    private void loadMedicines() {
        api.getMedicines().enqueue(new Callback<List<Medicine>>() {
            @Override
            public void onResponse(Call<List<Medicine>> call, Response<List<Medicine>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    List<Medicine> meds = response.body();

                    // сортировка по алфавиту по имени (без учёта регистра)
                    Collections.sort(meds, (m1, m2) ->
                            m1.getName().compareToIgnoreCase(m2.getName())
                    );

                    adapter.setItems(meds);
                } else {
                    Toast.makeText(MedicinesListActivity.this,
                            "Ошибка загрузки", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Medicine>> call, Throwable t) {
                Toast.makeText(MedicinesListActivity.this,
                        "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
