package com.example.firebasechatapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.firebasechatapp.R;
import com.example.firebasechatapp.utils.PreferenceManager;
import com.google.firebase.auth.FirebaseAuth;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";

    private TextView tvUsername, tvPhoneNumber, tvUserId;
    private TextView tvAvatarLarge;
    private Button btnLogout;

    private PreferenceManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            Log.d(TAG, "=== ProfileActivity onCreate START ===");

            setContentView(R.layout.activity_profile);

            // Setup Toolbar
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Mon Profil");
            }

            prefManager = new PreferenceManager(this);

            // Find views
            tvAvatarLarge = findViewById(R.id.tvAvatarLarge);
            tvUsername = findViewById(R.id.tvUsername);
            tvPhoneNumber = findViewById(R.id.tvPhoneNumber);
            tvUserId = findViewById(R.id.tvUserId);
            btnLogout = findViewById(R.id.btnLogout);

            // Check if views exist
            if (tvAvatarLarge == null || tvUsername == null || tvPhoneNumber == null ||
                    tvUserId == null || btnLogout == null) {
                Log.e(TAG, "One or more views is null!");
                Toast.makeText(this, "Erreur de chargement du profil", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            loadProfile();

            btnLogout.setOnClickListener(v -> logout());

            Log.d(TAG, "=== ProfileActivity onCreate END ===");

        } catch (Exception e) {
            Log.e(TAG, "CRASH in onCreate: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void loadProfile() {
        try {
            String username = prefManager.getUsername();
            String phoneNumber = prefManager.getPhoneNumber();
            String userId = prefManager.getUserId();

            Log.d(TAG, "Username: " + username);
            Log.d(TAG, "Phone: " + phoneNumber);
            Log.d(TAG, "UserId: " + userId);

            // Avatar avec initiale
            if (username != null && !username.isEmpty()) {
                String firstLetter = username.substring(0, 1).toUpperCase();
                tvAvatarLarge.setText(firstLetter);
            } else {
                tvAvatarLarge.setText("?");
            }

            tvUsername.setText(username != null ? username : "Inconnu");
            tvPhoneNumber.setText(phoneNumber != null ? phoneNumber : "Aucun");
            tvUserId.setText("ID: " + (userId != null ? userId.substring(0, Math.min(10, userId.length())) + "..." : "Aucun"));

        } catch (Exception e) {
            Log.e(TAG, "Error loading profile: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void logout() {
        try {
            FirebaseAuth.getInstance().signOut();
            prefManager.clearAll();

            Intent intent = new Intent(this, LoginPhoneNumberActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error logging out: " + e.getMessage());
            Toast.makeText(this, "Erreur de déconnexion", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}