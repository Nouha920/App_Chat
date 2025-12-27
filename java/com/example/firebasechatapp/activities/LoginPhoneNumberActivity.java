package com.example.firebasechatapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.firebasechatapp.R;
import com.example.firebasechatapp.utils.Constants;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import java.util.concurrent.TimeUnit;

public class LoginPhoneNumberActivity extends AppCompatActivity {

    private static final String TAG = "LoginPhoneNumber";

    private EditText etPhoneNumber;
    private Button btnSendOtp;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private String verificationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_phone);

        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        btnSendOtp = findViewById(R.id.btnSendOtp);
        progressBar = findViewById(R.id.progressBar);

        mAuth = FirebaseAuth.getInstance();

        btnSendOtp.setOnClickListener(v -> sendOtp());
    }

    private void sendOtp() {
        String phoneNumber = etPhoneNumber.getText().toString().trim();

        if (phoneNumber.isEmpty()) {
            etPhoneNumber.setError("Entrez votre numéro de téléphone");
            etPhoneNumber.requestFocus();
            return;
        }

        // FORMATAGE CORRECT DU NUMÉRO
        String fullPhoneNumber;
        if (phoneNumber.startsWith("+")) {
            // Si l'utilisateur entre déjà le code pays
            fullPhoneNumber = phoneNumber;
        } else if (phoneNumber.startsWith("0")) {
            // Format Tunisie: +216 suivi du numéro sans le 0
            fullPhoneNumber = "+216" + phoneNumber.substring(1);
        } else if (phoneNumber.startsWith("9") || phoneNumber.startsWith("5") || phoneNumber.startsWith("2")) {
            // Numéro tunisien sans 0
            fullPhoneNumber = "+216" + phoneNumber;
        } else {
            etPhoneNumber.setError("Format de numéro invalide");
            return;
        }

        Log.d(TAG, "Format du numéro: " + phoneNumber + " -> " + fullPhoneNumber);
        Log.d(TAG, "Envoi OTP vers: " + fullPhoneNumber);

        showLoading(true);

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(mAuth)
                .setPhoneNumber(fullPhoneNumber)
                .setTimeout(120L, TimeUnit.SECONDS) // Augmenté à 120 secondes
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        Log.d(TAG, "✓ Vérification automatique réussie");
                        showLoading(false);

                        // Connexion automatique
                        mAuth.signInWithCredential(credential)
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        navigateToOtpActivity(verificationId, fullPhoneNumber);
                                    }
                                });
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        showLoading(false);
                        Log.e(TAG, "✗ Échec de la vérification: " + e.getMessage());
                        Toast.makeText(LoginPhoneNumberActivity.this,
                                "Erreur: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onCodeSent(@NonNull String verificationId,
                                           @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        showLoading(false);
                        Log.d(TAG, "✓ Code OTP envoyé");
                        Log.d(TAG, "Verification ID: " + verificationId);

                        // Naviguer vers l'écran OTP
                        navigateToOtpActivity(verificationId, fullPhoneNumber);
                    }
                })
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void navigateToOtpActivity(String verificationId, String phoneNumber) {
        Intent intent = new Intent(LoginPhoneNumberActivity.this, LoginOtpActivity.class);
        intent.putExtra("verificationId", verificationId);
        intent.putExtra("phone", phoneNumber);
        startActivity(intent);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSendOtp.setEnabled(!show);
        etPhoneNumber.setEnabled(!show);
    }
}