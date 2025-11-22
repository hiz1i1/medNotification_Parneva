package com.example.mednotification_parneva;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mednotification_parneva.model.Intake;
import com.example.mednotification_parneva.network.ApiService;
import com.example.mednotification_parneva.network.RetrofitClient;
import com.example.mednotification_parneva.ui.IntakesAdapter;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_POST_NOTIFICATIONS = 1001;

    private ProgressBar progressBar;
    private IntakesAdapter adapter;
    private ApiService api;

    private Button btnAddMedicine;
    private Button btnAddIntake;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Разрешение на уведомления для Android 13+
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        REQ_POST_NOTIFICATIONS
                );
            }
        }

        // Toolbar + Drawer + NavigationView
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.nav_open,
                R.string.nav_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_today) {
                // Мы уже на экране "Сегодня" — просто закрываем меню
                drawerLayout.closeDrawers();
                return true;
            } else if (id == R.id.nav_history) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
            } else if (id == R.id.nav_medicines) {
                startActivity(new Intent(MainActivity.this, MedicinesListActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }

            drawerLayout.closeDrawers();
            return true;
        });

        // Кнопки "Добавить лекарство" и "Добавить приём"
        btnAddMedicine = findViewById(R.id.btnAddMedicine);
        btnAddMedicine.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddMedicineActivity.class);
            startActivity(intent);
        });

        btnAddIntake = findViewById(R.id.btnAddIntake);
        btnAddIntake.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddIntakeActivity.class);
            startActivity(intent);
        });

        // Инициализация API
        api = RetrofitClient.getApiService();

        // Прогресс и список приёмов
        progressBar = findViewById(R.id.progressBar);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        adapter = new IntakesAdapter(this::markAsTaken);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Первичная загрузка
        loadTodayIntakes();
    }

    private void loadTodayIntakes() {
        progressBar.setVisibility(View.VISIBLE);
        api.getTodayIntakes().enqueue(new Callback<List<Intake>>() {
            @Override
            public void onResponse(Call<List<Intake>> call, Response<List<Intake>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setItems(response.body());
                } else {
                    Toast.makeText(MainActivity.this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Intake>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void markAsTaken(Intake intake) {
        api.takeIntake(intake.getId()).enqueue(new Callback<Intake>() {
            @Override
            public void onResponse(Call<Intake> call, Response<Intake> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Отмечено как принято", Toast.LENGTH_SHORT).show();
                    loadTodayIntakes();
                } else {
                    Toast.makeText(MainActivity.this, "Ошибка обновления", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Intake> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTodayIntakes();
    }
}
