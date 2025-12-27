package com.example.firebasechatapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import com.example.firebasechatapp.R;
import com.example.firebasechatapp.utils.PreferenceManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {

    private static final String TAG = "SplashActivity";
    private PreferenceManager prefManager;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        Log.d(TAG, "=== SplashActivity démarré ===");

        try {
            // Initialiser les composants Firebase
            mAuth = FirebaseAuth.getInstance();
            FirebaseFirestore.getInstance(); // Juste pour initialiser
            prefManager = new PreferenceManager(this);

            Log.d(TAG, "Composants initialisés");

            // Attendre 2 secondes puis rediriger
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                checkUserAndRedirect();
            }, 2000);

        } catch (Exception e) {
            Log.e(TAG, "Erreur dans onCreate: " + e.getMessage());
            redirectToLogin();
        }
    }

    private void checkUserAndRedirect() {
        try {
            // Vérifier si l'utilisateur est déjà connecté via Firebase
            if (mAuth.getCurrentUser() != null) {
                Log.d(TAG, "Utilisateur Firebase connecté: " + mAuth.getCurrentUser().getUid());
                redirectToMainActivity();
            }
            // Vérifier dans les préférences
            else if (prefManager.isLoggedIn() && prefManager.getUserId() != null) {
                Log.d(TAG, "Utilisateur trouvé dans les préférences");
                redirectToMainActivity();
            } else {
                Log.d(TAG, "Aucun utilisateur connecté");
                redirectToLogin();
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur vérification utilisateur: " + e.getMessage());
            redirectToLogin();
        }
    }

    private void redirectToMainActivity() {
        Log.d(TAG, "Redirection vers MainActivity");

        try {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Erreur redirection MainActivity: " + e.getMessage());
            // En cas d'erreur, aller à l'écran de login
            redirectToLogin();
        }
    }

    private void redirectToLogin() {
        Log.d(TAG, "Redirection vers LoginPhoneNumberActivity");

        try {
            Intent intent = new Intent(SplashActivity.this, LoginPhoneNumberActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Erreur redirection login: " + e.getMessage());
            finish();
        }
    }
}