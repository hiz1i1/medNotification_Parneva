package com.example.mednotification_parneva;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mednotification_parneva.network.ApiService;
import com.example.mednotification_parneva.network.RetrofitClient;
import com.example.mednotification_parneva.network.auth.AuthResponse;
import com.example.mednotification_parneva.network.auth.LoginRequest;
import com.example.mednotification_parneva.network.auth.RegisterRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etFullName;
    private Button btnLogin, btnRegister;
    private ProgressBar progress;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // если токен уже есть — сразу в MainActivity
        if (AuthStorage.getToken() != null) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etFullName = findViewById(R.id.etFullName);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        progress = findViewById(R.id.progress);

        ApiService api = RetrofitClient.getApiService();

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Введите email и пароль", Toast.LENGTH_SHORT).show();
                return;
            }

            progress.setVisibility(View.VISIBLE);

            api.login(new LoginRequest(email, pass)).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    progress.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null) {
                        AuthStorage.saveToken(response.body().getToken());
                        openMain();
                    } else {
                        Toast.makeText(LoginActivity.this, "Ошибка логина", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    progress.setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnRegister.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            String name = etFullName.getText().toString().trim();

            if (email.isEmpty() || pass.isEmpty() || name.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            progress.setVisibility(View.VISIBLE);

            api.register(new RegisterRequest(email, pass, name)).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    progress.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null) {
                        AuthStorage.saveToken(response.body().getToken());
                        openMain();
                    } else {
                        Toast.makeText(LoginActivity.this, "Ошибка регистрации", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    progress.setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
