package com.example.firebasechatapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.firebasechatapp.R;
import com.example.firebasechatapp.utils.Constants;
import com.example.firebasechatapp.utils.PreferenceManager;
import com.example.firebasechatapp.utils.Utils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import java.util.HashMap;
import java.util.Map;

public class LoginUsernameActivity extends AppCompatActivity {

    private static final String TAG = "LoginUsernameActivity";

    private EditText etUsername;
    private Button btnContinue;
    private ProgressBar progressBar;

    private PreferenceManager prefManager;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String phoneNumber;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate démarré");

        try {
            setContentView(R.layout.activity_login_username);
            Log.d(TAG, "Layout chargé avec succès");

            initViews();

            // Initialiser Firebase
            mAuth = FirebaseAuth.getInstance();
            db = FirebaseFirestore.getInstance();
            prefManager = new PreferenceManager(this);

            // Récupérer les données d'intent
            phoneNumber = getIntent().getStringExtra(Constants.EXTRA_PHONE_NUMBER);
            userId = getIntent().getStringExtra(Constants.EXTRA_USER_ID);

            Log.d(TAG, "Numéro reçu: " + phoneNumber);
            Log.d(TAG, "User ID reçu: " + userId);

            // Vérifier si les données sont présentes
            if (phoneNumber == null || phoneNumber.isEmpty()) {
                Log.e(TAG, "Numéro de téléphone manquant!");
                Toast.makeText(this, "Erreur: numéro manquant", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            if (userId == null || userId.isEmpty()) {
                Log.e(TAG, "User ID manquant!");
                Toast.makeText(this, "Erreur: ID utilisateur manquant", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // Configurer le bouton
            btnContinue.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    createUserAccount();
                }
            });

            Log.d(TAG, "LoginUsernameActivity initialisé avec succès");

        } catch (Exception e) {
            Log.e(TAG, "ERREUR CRITIQUE dans onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur d'initialisation", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            etUsername = findViewById(R.id.etUsername);
            btnContinue = findViewById(R.id.btnContinue);
            progressBar = findViewById(R.id.progressBar);

            if (etUsername == null) {
                throw new RuntimeException("etUsername introuvable");
            }
            if (btnContinue == null) {
                throw new RuntimeException("btnContinue introuvable");
            }
            if (progressBar == null) {
                throw new RuntimeException("progressBar introuvable");
            }

            Log.d(TAG, "Toutes les vues initialisées");
        } catch (Exception e) {
            Log.e(TAG, "Erreur initViews: " + e.getMessage());
            throw e;
        }
    }

    private void createUserAccount() {
        try {
            String username = etUsername.getText().toString().trim();

            if (!Utils.isValidUsername(username)) {
                Utils.showToast(this, "Le nom d'utilisateur doit contenir au moins 3 caractères");
                return;
            }

            showLoading(true);

            // Vérifier si l'username est déjà pris
            checkUsernameAvailability(username);

        } catch (Exception e) {
            Log.e(TAG, "Erreur createUserAccount: " + e.getMessage());
            showLoading(false);
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void checkUsernameAvailability(String username) {
        try {
            db.collection("users")
                    .whereEqualTo("username", username.toLowerCase())
                    .get()
                    .addOnCompleteListener(task -> {
                        try {
                            if (task.isSuccessful()) {
                                if (task.getResult().isEmpty()) {
                                    // Username disponible
                                    createNewUserInFirestore(username);
                                } else {
                                    showLoading(false);
                                    Utils.showToast(LoginUsernameActivity.this,
                                            "Ce nom d'utilisateur est déjà pris");
                                }
                            } else {
                                showLoading(false);
                                Log.e(TAG, "Erreur vérification username: " + task.getException());
                                Toast.makeText(LoginUsernameActivity.this,
                                        "Erreur de vérification", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            showLoading(false);
                            Log.e(TAG, "Erreur dans onComplete: " + e.getMessage());
                        }
                    });
        } catch (Exception e) {
            showLoading(false);
            Log.e(TAG, "Erreur checkUsernameAvailability: " + e.getMessage());
        }
    }

    private void createNewUserInFirestore(String username) {
        try {
            // Obtenir le token FCM
            FirebaseMessaging.getInstance().getToken()
                    .addOnCompleteListener(task -> {
                        try {
                            String fcmToken = "";
                            if (task.isSuccessful() && task.getResult() != null) {
                                fcmToken = task.getResult();
                                Log.d(TAG, "FCM Token obtenu");
                            } else {
                                Log.w(TAG, "Échec de l'obtention du token FCM");
                            }

                            // Créer l'objet utilisateur
                            Map<String, Object> user = new HashMap<>();
                            user.put("userId", userId);
                            user.put("username", username);
                            user.put("phoneNumber", phoneNumber);
                            user.put("fcmToken", fcmToken);
                            user.put("online", true);
                            user.put("createdAt", System.currentTimeMillis());
                            user.put("lastSeen", System.currentTimeMillis());

                            String finalFcmToken = fcmToken;

                            // Sauvegarder dans Firestore
                            db.collection("users")
                                    .document(userId)
                                    .set(user)
                                    .addOnCompleteListener(saveTask -> {
                                        try {
                                            if (saveTask.isSuccessful()) {
                                                Log.d(TAG, "✅ Nouvel utilisateur créé: " + username);

                                                // Sauvegarder localement
                                                prefManager.saveUserDetails(userId, username, phoneNumber);
                                                if (!finalFcmToken.isEmpty()) {
                                                    prefManager.putString(Constants.KEY_FCM_TOKEN, finalFcmToken);
                                                }

                                                showLoading(false);
                                                Toast.makeText(LoginUsernameActivity.this,
                                                        "Bienvenue " + username + " !",
                                                        Toast.LENGTH_SHORT).show();

                                                // Naviguer vers MainActivity
                                                navigateToMainActivity();
                                            } else {
                                                showLoading(false);
                                                Log.e(TAG, "✗ Erreur création utilisateur: " + saveTask.getException());
                                                Toast.makeText(LoginUsernameActivity.this,
                                                        "Erreur lors de la création du compte",
                                                        Toast.LENGTH_SHORT).show();
                                            }
                                        } catch (Exception e) {
                                            showLoading(false);
                                            Log.e(TAG, "Erreur dans saveTask: " + e.getMessage());
                                        }
                                    });
                        } catch (Exception e) {
                            showLoading(false);
                            Log.e(TAG, "Erreur dans getToken: " + e.getMessage());
                        }
                    });
        } catch (Exception e) {
            showLoading(false);
            Log.e(TAG, "Erreur createNewUserInFirestore: " + e.getMessage());
        }
    }

    private void navigateToMainActivity() {
        Log.d(TAG, "Navigation vers MainActivity");

        try {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Erreur navigateToMainActivity: " + e.getMessage());

            // Plan B
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void showLoading(boolean show) {
        try {
            runOnUiThread(() -> {
                if (progressBar != null) {
                    progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
                }
                if (btnContinue != null) {
                    btnContinue.setEnabled(!show);
                }
                if (etUsername != null) {
                    etUsername.setEnabled(!show);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Erreur showLoading: " + e.getMessage());
        }
    }
}