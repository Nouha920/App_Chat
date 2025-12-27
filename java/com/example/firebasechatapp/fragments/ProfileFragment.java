package com.example.firebasechatapp.fragments;



import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import com.example.firebasechatapp.R;
import com.example.firebasechatapp.activities.LoginPhoneNumberActivity;
import com.example.firebasechatapp.utils.Constants;
import com.example.firebasechatapp.utils.PreferenceManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

public class ProfileFragment extends Fragment {

    private TextView tvUsername, tvPhoneNumber;
    private Button btnLogout;

    private PreferenceManager prefManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initViews(view);

        prefManager = new PreferenceManager(requireContext());

        loadUserProfile();

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });

        return view;
    }

    private void initViews(View view) {
        tvUsername = view.findViewById(R.id.tvUsername);
        tvPhoneNumber = view.findViewById(R.id.tvPhoneNumber);
        btnLogout = view.findViewById(R.id.btnLogout);
    }

    private void loadUserProfile() {
        String username = prefManager.getUsername();
        String phoneNumber = prefManager.getPhoneNumber();

        tvUsername.setText(username != null ? username : "N/A");
        tvPhoneNumber.setText(phoneNumber != null ? phoneNumber : "N/A");
    }

    private void logout() {
        // Update user status to offline
        String userId = prefManager.getUserId();
        if (userId != null) {
            FirebaseDatabase.getInstance()
                    .getReference(Constants.USERS)
                    .child(userId)
                    .child("online")
                    .setValue(false);

            FirebaseDatabase.getInstance()
                    .getReference(Constants.USERS)
                    .child(userId)
                    .child("lastSeen")
                    .setValue(System.currentTimeMillis());
        }

        // Sign out from Firebase Auth
        FirebaseAuth.getInstance().signOut();

        // Clear local preferences


        // Navigate to login screen
        Intent intent = new Intent(requireContext(), LoginPhoneNumberActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
