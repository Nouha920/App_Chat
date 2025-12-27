package com.example.firebasechatapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    private static final String PREF_NAME = "FirebaseChatPrefs";
    private final SharedPreferences preferences;
    private final SharedPreferences.Editor editor;

    public PreferenceManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
    }

    // Méthode pour sauvegarder les détails de l'utilisateur
    public void saveUserDetails(String userId, String username, String phoneNumber) {
        editor.putString(Constants.KEY_USER_ID, userId);
        editor.putString(Constants.KEY_USER_NAME, username);
        editor.putString(Constants.KEY_PHONE_NUMBER, phoneNumber);
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    // Méthode générique pour sauvegarder une chaîne
    public void putString(String key, String value) {
        editor.putString(key, value);
        editor.apply();
    }

    // Méthode pour sauvegarder le token FCM (alias de putString)
    public void saveFcmToken(String token) {
        putString(Constants.KEY_FCM_TOKEN, token);
    }

    // Méthode pour récupérer une chaîne
    public String getString(String key) {
        return preferences.getString(key, null);
    }

    // Méthode pour récupérer le token FCM
    public String getFcmToken() {
        return getString(Constants.KEY_FCM_TOKEN);
    }

    // Getters pour les infos utilisateur
    public String getUserId() {
        return preferences.getString(Constants.KEY_USER_ID, null);
    }

    public String getUsername() {
        return preferences.getString(Constants.KEY_USER_NAME, null);
    }

    public String getPhoneNumber() {
        return preferences.getString(Constants.KEY_PHONE_NUMBER, null);
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    // Méthode pour effacer toutes les données
    public void clearAll() {
        editor.clear();
        editor.apply();
    }
}