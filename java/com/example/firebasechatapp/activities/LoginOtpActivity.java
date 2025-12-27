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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class LoginOtpActivity extends AppCompatActivity {

    private static final String TAG = "LoginOtpActivity";

    private EditText etOtp;
    private Button btnVerify;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private PreferenceManager prefManager;

    private String verificationId;
    private String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_otp);

        try {
            etOtp = findViewById(R.id.etOtp);
            btnVerify = findViewById(R.id.btnVerify);
            progressBar = findViewById(R.id.progressBar);

            mAuth = FirebaseAuth.getInstance();
            db = FirebaseFirestore.getInstance();
            prefManager = new PreferenceManager(this);

            verificationId = getIntent().getStringExtra("verificationId");
            phoneNumber = getIntent().getStringExtra("phone");

            Log.d(TAG, "Phone: " + phoneNumber);

            btnVerify.setOnClickListener(v -> verifyOtp());

        } catch (Exception e) {
            Log.e(TAG, "Erreur onCreate: " + e.getMessage());
            Toast.makeText(this, "Erreur d'initialisation", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void verifyOtp() {
        String code = etOtp.getText().toString().trim();
        Log.d(TAG, "Code OTP saisi : " + code);  // Ajoutez ça
        if (code.isEmpty() || code.length() != 6) {
            etOtp.setError("Entrez le code à 6 chiffres");
            etOtp.requestFocus();
            return;
        }
        showLoading(true);
        try {
            PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
            Log.d(TAG, "Credential créé");  // Ajoutez ça
            signInWithCredential(credential);
        } catch (Exception e) {
            showLoading(false);
            Log.e(TAG, "Erreur dans verifyOtp : " + e.getMessage());  // Ajoutez ça
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "✓ Firebase Auth success");

                        if (mAuth.getCurrentUser() != null) {
                            String userId = mAuth.getCurrentUser().getUid();
                            Log.d(TAG, "✓ User ID: " + userId);

                            // Vérifier si le numéro existe déjà
                            checkIfPhoneNumberExists(userId);
                        } else {
                            showLoading(false);
                            Toast.makeText(this, "Erreur d'authentification", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        showLoading(false);
                        Log.e(TAG, "✗ Firebase Auth failed", task.getException());
                        Toast.makeText(this, "Code OTP incorrect", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkIfPhoneNumberExists(String userId) {
        Log.d(TAG, "Recherche du numéro: " + phoneNumber);

        db.collection("users")
                .whereEqualTo("phoneNumber", phoneNumber)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        // Numéro trouvé - utilisateur existant
                        Log.d(TAG, "✅ Numéro trouvé");

                        for (QueryDocumentSnapshot document : querySnapshot) {
                            String existingUserId = document.getId();
                            String existingUsername = document.getString("username");
                            String existingPhone = document.getString("phoneNumber");

                            if (existingUserId.equals(userId)) {
                                // Même utilisateur
                                loginExistingUser(existingUserId, existingUsername, existingPhone);
                            } else {
                                // Numéro utilisé par un autre compte
                                showLoading(false);
                                Toast.makeText(this,
                                        "Ce numéro est déjà utilisé par un autre compte",
                                        Toast.LENGTH_LONG).show();
                                mAuth.signOut();
                                finish();
                            }
                            return;
                        }
                    } else {
                        // Nouvel utilisateur
                        Log.d(TAG, "❌ Numéro non trouvé - nouvel utilisateur");
                        navigateToUsernameActivity(userId);
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "✗ Erreur Firestore: " + e.getMessage());
                    Toast.makeText(this, "Erreur de connexion", Toast.LENGTH_SHORT).show();
                });
    }

    private void loginExistingUser(String userId, String username, String phoneNumber) {
        Log.d(TAG, "Connexion utilisateur existant: " + username);

        // Sauvegarder dans SharedPreferences
        prefManager.saveUserDetails(userId, username, phoneNumber);

        showLoading(false);
        Toast.makeText(this, "Bon retour " + username + " !", Toast.LENGTH_SHORT).show();

        // Naviguer vers MainActivity
        navigateToMainActivity();
    }

    // Dans LoginOtpActivity, modifiez la méthode navigateToUsernameActivity
    private void navigateToUsernameActivity(String userId) {
        showLoading(false);
        Log.d(TAG, "→→ Navigation vers LoginUsernameActivity");

        // Vérifier que les données sont présentes
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            Log.e(TAG, "phoneNumber est null ou vide!");
            Toast.makeText(this, "Erreur de données", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userId == null || userId.isEmpty()) {
            Log.e(TAG, "userId est null ou vide!");
            Toast.makeText(this, "Erreur de données", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Intent intent = new Intent(this, LoginUsernameActivity.class);
            intent.putExtra(Constants.EXTRA_PHONE_NUMBER, phoneNumber);
            intent.putExtra(Constants.EXTRA_USER_ID, userId);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors du démarrage de LoginUsernameActivity: " + e.getMessage());
            Toast.makeText(this, "Erreur de navigation", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnVerify.setEnabled(!show);
    }
}