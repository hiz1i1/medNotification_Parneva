package com.example.mednotification_parneva;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mednotification_parneva.model.Intake;
import com.example.mednotification_parneva.network.ApiService;
import com.example.mednotification_parneva.network.RetrofitClient;
import com.example.mednotification_parneva.ui.HistoryAdapter;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryActivity extends AppCompatActivity {

    private HistoryAdapter adapter;
    private ApiService api;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        api = RetrofitClient.getApiService();

        Button btnCreate = findViewById(R.id.btnCreateIntakeFromHistory);
        Button btnBack = findViewById(R.id.btnBackFromHistory);

        btnCreate.setOnClickListener(v ->
                startActivity(new Intent(HistoryActivity.this, AddIntakeActivity.class)));

        btnBack.setOnClickListener(v -> finish());


        RecyclerView rv = findViewById(R.id.rvHistory);
        adapter = new HistoryAdapter();
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        loadHistory();
    }

    private void loadHistory() {
        api.getAllIntakes().enqueue(new Callback<List<Intake>>() {
            @Override
            public void onResponse(Call<List<Intake>> call, Response<List<Intake>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    List<Intake> list = response.body();

                    // сортировка по дате приёма (по scheduledAt)
                    // ISO-формат "yyyy-MM-dd'T'HH:mm:ss" корректно сортируется как строка
                    Collections.sort(list, (i1, i2) ->
                            i1.getScheduledAt().compareTo(i2.getScheduledAt())
                    );

                    adapter.setItems(list);
                } else {
                    Toast.makeText(HistoryActivity.this,
                            "Ошибка загрузки истории", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Intake>> call, Throwable t) {
                Toast.makeText(HistoryActivity.this,
                        "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
