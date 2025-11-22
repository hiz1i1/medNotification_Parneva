package com.example.mednotification_parneva.network;

import com.example.mednotification_parneva.model.CreateIntakeRequest;
import com.example.mednotification_parneva.model.Intake;
import com.example.mednotification_parneva.model.Medicine;
import com.example.mednotification_parneva.network.auth.AuthResponse;
import com.example.mednotification_parneva.network.auth.LoginRequest;
import com.example.mednotification_parneva.network.auth.RegisterRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    // ---------- АВТОРИЗАЦИЯ ----------

    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    // ---------- ЛЕКАРСТВА ----------

    @GET("medicines")
    Call<List<Medicine>> getMedicines();

    @GET("medicines/{id}")
    Call<Medicine> getMedicine(@Path("id") Long id);

    @POST("medicines")
    Call<Medicine> createMedicine(@Body Medicine medicine);

    @PUT("medicines/{id}")
    Call<Medicine> updateMedicine(@Path("id") Long id, @Body Medicine medicine);

    @DELETE("medicines/{id}")
    Call<Void> deleteMedicine(@Path("id") Long id);

    @POST("medicines/{id}/deactivate")
    Call<Medicine> deactivateMedicine(@Path("id") Long id);

    // ---------- ПРИЁМЫ ----------

    @GET("intakes/today")
    Call<List<Intake>> getTodayIntakes();

    @GET("intakes")
    Call<List<Intake>> getAllIntakes();

    @POST("intakes")
    Call<Intake> createIntake(@Body CreateIntakeRequest request);

    @GET("intakes/{id}")
    Call<Intake> getIntake(@Path("id") Long id);

    @PUT("intakes/{id}")
    Call<Intake> updateIntake(@Path("id") Long id, @Body CreateIntakeRequest request);

    @DELETE("intakes/{id}")
    Call<Void> deleteIntake(@Path("id") Long id);

    @POST("intakes/{id}/take")
    Call<Intake> takeIntake(@Path("id") Long id);
}
