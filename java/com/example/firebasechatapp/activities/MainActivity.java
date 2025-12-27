package com.example.firebasechatapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.firebasechatapp.R;
import com.example.firebasechatapp.adapters.UserAdapter;
import com.example.firebasechatapp.models.User;
import com.example.firebasechatapp.utils.Constants;
import com.example.firebasechatapp.utils.PreferenceManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private List<User> userList;
    private ProgressBar progressBar;

    private PreferenceManager prefManager;
    private FirebaseFirestore db;
    private String currentUserId;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            Log.d(TAG, "=== MainActivity onCreate START ===");

            setContentView(R.layout.activity_main_users);

            // Setup Toolbar
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Utilisateurs");
            }

            prefManager = new PreferenceManager(this);
            db = FirebaseFirestore.getInstance();

            currentUserId = prefManager.getUserId();
            currentUsername = prefManager.getUsername();

            Log.d(TAG, "UserId: " + currentUserId);
            Log.d(TAG, "Username: " + currentUsername);

            if (currentUserId == null) {
                Log.e(TAG, "User ID is null, redirecting to login");
                redirectToLogin();
                return;
            }

            recyclerView = findViewById(R.id.recyclerView);
            progressBar = findViewById(R.id.progressBar);

            setupRecyclerView();
            loadUsers();
            updateUserStatus(true);

            Log.d(TAG, "=== MainActivity onCreate END ===");

        } catch (Exception e) {
            Log.e(TAG, "CRASH in onCreate: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupRecyclerView() {
        userList = new ArrayList<>();
        userAdapter = new UserAdapter(userList, user -> openChatWithUser(user));

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(userAdapter);
    }

    private void loadUsers() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("users")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    userList.clear();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        User user = document.toObject(User.class);

                        if (user != null && user.getUserId() != null &&
                                !user.getUserId().equals(currentUserId)) {
                            userList.add(user);
                        }
                    }

                    progressBar.setVisibility(View.GONE);
                    userAdapter.notifyDataSetChanged();

                    Log.d(TAG, "Loaded " + userList.size() + " users");

                    if (userList.isEmpty()) {
                        Toast.makeText(this, "Aucun utilisateur trouvé", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "Error loading users: " + e.getMessage());
                    Toast.makeText(this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
                });
    }

    private void openChatWithUser(User user) {
        Log.d(TAG, "Opening chat with: " + user.getUsername());

        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra(Constants.EXTRA_USER_ID, user.getUserId());
        intent.putExtra(Constants.EXTRA_USERNAME, user.getUsername());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        if (searchView != null) {
            searchView.setQueryHint("Rechercher un utilisateur...");
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    userAdapter.filter(newText);
                    return true;
                }
            });
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.action_logout) {
            logout();
            return true;
        } else if (itemId == R.id.action_refresh) {
            loadUsers();
            return true;
        } else if (itemId == R.id.action_profile) {
            openProfile();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        startActivity(intent);
    }

    private void logout() {
        updateUserStatus(false);
        FirebaseAuth.getInstance().signOut();
        prefManager.clearAll();
        redirectToLogin();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginPhoneNumberActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void updateUserStatus(boolean online) {
        if (currentUserId != null) {
            Map<String, Object> updates = new HashMap<>();
            updates.put("online", online);
            updates.put("lastSeen", System.currentTimeMillis());

            db.collection("users")
                    .document(currentUserId)
                    .update(updates)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Status updated: " + online);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error updating status: " + e.getMessage());
                    });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUserStatus(true);
        loadUsers();
    }

    @Override
    protected void onPause() {
        super.onPause();
        updateUserStatus(false);
    }
}