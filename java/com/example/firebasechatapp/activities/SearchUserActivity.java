package com.example.firebasechatapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebasechatapp.R;
import com.example.firebasechatapp.adapters.UserAdapter;
import com.example.firebasechatapp.models.Chat;
import com.example.firebasechatapp.models.User;
import com.example.firebasechatapp.utils.Constants;
import com.example.firebasechatapp.utils.PreferenceManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SearchUserActivity extends AppCompatActivity {

    private static final String TAG = "SearchUserActivity";

    private EditText etSearch;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private ImageButton btnBack;

    private UserAdapter userAdapter;
    private List<User> userList;
    private List<User> allUsersList;
    private FirebaseFirestore db;
    private PreferenceManager prefManager;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_user);

        etSearch = findViewById(R.id.etSearch);
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);

        prefManager = new PreferenceManager(this);
        currentUserId = prefManager.getUserId();

        // Initialiser Firestore
        db = FirebaseFirestore.getInstance();

        allUsersList = new ArrayList<>();
        userList = new ArrayList<>();

        // Créer l'adapter
        userAdapter = new UserAdapter(userList, user -> openChat(user));

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(userAdapter);

        // Gestion du bouton retour
        btnBack.setOnClickListener(v -> {
            onBackPressed();
        });

        // Gestion de la recherche en temps réel
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchUsers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Charger tous les utilisateurs au démarrage
        loadAllUsers();
    }

    private void loadAllUsers() {
        showLoading(true);

        db.collection(Constants.COLLECTION_USERS)
                .addSnapshotListener((querySnapshot, error) -> {
                    if (error != null) {
                        showLoading(false);
                        Log.e(TAG, "Erreur lors du chargement des utilisateurs: " + error.getMessage());
                        Toast.makeText(this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (querySnapshot != null && !querySnapshot.isEmpty()) {
                        allUsersList.clear();
                        userList.clear();

                        for (QueryDocumentSnapshot document : querySnapshot) {
                            // Récupérer les données de l'utilisateur
                            String userId = document.getString("userId");
                            String username = document.getString("username");
                            String phoneNumber = document.getString("phoneNumber");
                            String fcmToken = document.getString("fcmToken");
                            Boolean online = document.getBoolean("online");
                            Long createdAt = document.getLong("createdAt");
                            Long lastSeen = document.getLong("lastSeen");

                            // Créer l'objet User
                            User user = new User();
                            user.setUserId(userId);
                            user.setUsername(username);
                            user.setPhoneNumber(phoneNumber);
                            user.setFcmToken(fcmToken);
                            user.setOnline(online != null ? online : false);
                            user.setLastSeen(lastSeen != null ? lastSeen : 0);

                            // Ignorer l'utilisateur courant
                            if (userId != null && !userId.equals(currentUserId)) {
                                allUsersList.add(user);
                            }
                        }

                        // Afficher tous les utilisateurs initialement
                        userList.addAll(allUsersList);
                        userAdapter.notifyDataSetChanged();
                    } else {
                        Log.d(TAG, "Aucun utilisateur trouvé");
                    }

                    showLoading(false);
                });
    }

    private void searchUsers(String query) {
        if (query == null || query.trim().isEmpty()) {
            // Si la recherche est vide, afficher tous les utilisateurs
            userList.clear();
            userList.addAll(allUsersList);
            userAdapter.notifyDataSetChanged();
            return;
        }

        String searchQuery = query.toLowerCase().trim();

        // Filtrer la liste complète en mémoire
        List<User> filteredList = new ArrayList<>();

        for (User user : allUsersList) {
            // Recherche dans username et phoneNumber
            String username = user.getUsername() != null ? user.getUsername().toLowerCase() : "";
            String phoneNumber = user.getPhoneNumber() != null ? user.getPhoneNumber() : "";

            if (username.contains(searchQuery) || phoneNumber.contains(searchQuery)) {
                filteredList.add(user);
            }
        }

        // Mettre à jour la liste affichée
        userList.clear();
        userList.addAll(filteredList);
        userAdapter.notifyDataSetChanged();

        // Optionnel: Si aucun résultat, rechercher directement dans Firestore
        if (filteredList.isEmpty()) {
            searchUsersInFirestore(query);
        }
    }

    private void searchUsersInFirestore(String query) {
        if (query.isEmpty()) return;

        String searchQuery = query.toLowerCase().trim();

        // Rechercher par username (en ignorant la casse avec des indexes)
        db.collection(Constants.COLLECTION_USERS)
                .orderBy("username")
                .startAt(searchQuery)
                .endAt(searchQuery + "\uf8ff")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                        userList.clear();

                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            // Récupérer les données de l'utilisateur
                            String userId = document.getString("userId");
                            String username = document.getString("username");
                            String phoneNumber = document.getString("phoneNumber");
                            String fcmToken = document.getString("fcmToken");
                            Boolean online = document.getBoolean("online");
                            Long createdAt = document.getLong("createdAt");
                            Long lastSeen = document.getLong("lastSeen");

                            // Créer l'objet User
                            User user = new User();
                            user.setUserId(userId);
                            user.setUsername(username);
                            user.setPhoneNumber(phoneNumber);
                            user.setFcmToken(fcmToken);
                            user.setOnline(online != null ? online : false);
                            user.setLastSeen(lastSeen != null ? lastSeen : 0);

                            // Ignorer l'utilisateur courant
                            if (userId != null && !userId.equals(currentUserId)) {
                                userList.add(user);
                            }
                        }

                        userAdapter.notifyDataSetChanged();

                        if (userList.isEmpty()) {
                            Toast.makeText(this, "Aucun utilisateur trouvé", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erreur lors de la recherche Firestore: " + e.getMessage());
                });
    }

    private void openChat(User user) {
        if (user == null || user.getUserId() == null) {
            Toast.makeText(this, "Utilisateur invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        // Vérifier si un chat existe déjà entre les deux utilisateurs
        db.collection(Constants.COLLECTION_CHATS)
                .whereEqualTo("user1Id", currentUserId)
                .whereEqualTo("user2Id", user.getUserId())
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots1 -> {
                    if (queryDocumentSnapshots1 != null && !queryDocumentSnapshots1.isEmpty()) {
                        // Chat existe déjà (user1 = moi, user2 = l'autre)
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots1) {
                            String chatId = document.getId();
                            openChatActivity(user, chatId);
                            return;
                        }
                    }

                    // Vérifier l'autre combinaison (user1 = l'autre, user2 = moi)
                    db.collection(Constants.COLLECTION_CHATS)
                            .whereEqualTo("user1Id", user.getUserId())
                            .whereEqualTo("user2Id", currentUserId)
                            .limit(1)
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots2 -> {
                                if (queryDocumentSnapshots2 != null && !queryDocumentSnapshots2.isEmpty()) {
                                    // Chat existe déjà
                                    for (QueryDocumentSnapshot document : queryDocumentSnapshots2) {
                                        String chatId = document.getId();
                                        openChatActivity(user, chatId);
                                        return;
                                    }
                                }

                                // Aucun chat existant, créer un nouveau
                                createNewChat(user);
                            })
                            .addOnFailureListener(e -> {
                                showLoading(false);
                                Log.e(TAG, "Erreur lors de la vérification du chat: " + e.getMessage());
                                Toast.makeText(this, "Erreur de connexion", Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Erreur lors de la vérification du chat: " + e.getMessage());
                    Toast.makeText(this, "Erreur de connexion", Toast.LENGTH_SHORT).show();
                });
    }

    private void createNewChat(User user) {
        // Générer un ID de chat unique
        String chatId = db.collection(Constants.COLLECTION_CHATS).document().getId();

        // Créer un nouvel objet Chat avec Map
        Map<String, Object> chatData = new HashMap<>();
        chatData.put("chatId", chatId);
        chatData.put("user1Id", currentUserId);
        chatData.put("user2Id", user.getUserId());
        chatData.put("user1Name", prefManager.getUsername());
        chatData.put("user2Name", user.getUsername());
        chatData.put("lastMessage", "");
        chatData.put("lastMessageTimestamp", System.currentTimeMillis());
        chatData.put("createdAt", System.currentTimeMillis());

        // Sauvegarder dans Firestore
        db.collection(Constants.COLLECTION_CHATS)
                .document(chatId)
                .set(chatData)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    openChatActivity(user, chatId);
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Erreur lors de la création du chat: " + e.getMessage());
                    Toast.makeText(this, "Erreur de création du chat", Toast.LENGTH_SHORT).show();
                });
    }

    private void openChatActivity(User user, String chatId) {
        Intent intent = new Intent(SearchUserActivity.this, ChatActivity.class);
        intent.putExtra(Constants.EXTRA_USER_ID, user.getUserId());
        intent.putExtra(Constants.EXTRA_USERNAME, user.getUsername());
        intent.putExtra(Constants.EXTRA_CHAT_ID, chatId);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        etSearch.setEnabled(!show);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rafraîchir la liste des utilisateurs quand on revient sur cette activité
        if (allUsersList.isEmpty()) {
            loadAllUsers();
        }
    }
}