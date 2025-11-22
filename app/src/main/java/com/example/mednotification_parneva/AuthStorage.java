package com.example.mednotification_parneva;

import android.content.Context;
import android.content.SharedPreferences;

public class AuthStorage {

    private static final String PREFS = "auth_prefs";
    private static final String KEY_TOKEN = "jwt_token";

    private final SharedPreferences prefs;

    public AuthStorage(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    private static SharedPreferences getPrefs() {
        return App.getInstance().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void saveToken(String token) {
        getPrefs().edit().putString(KEY_TOKEN, token).apply();
    }

    public static String getToken() {
        return getPrefs().getString(KEY_TOKEN, null);
    }

    public static void clearToken() {
        getPrefs().edit().remove(KEY_TOKEN).apply();
    }

}
