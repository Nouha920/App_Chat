package com.example.firebasechatapp.utils;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserHelper {

    private static DatabaseReference getUsersRef() {
        return FirebaseDatabase.getInstance().getReference("users");
    }

    // Get all users except current user
    public interface OnUsersLoadedListener {
        void onUsersLoaded(List<Map<String, Object>> users);
        void onError(String error);
    }

    public static void getAllUsers(String currentUserId, OnUsersLoadedListener listener) {
        getUsersRef().addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<Map<String, Object>> users = new ArrayList<>();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Map<String, Object> user = (Map<String, Object>) snapshot.getValue();
                    if (user != null) {
                        String userId = (String) user.get("userId");

                        // Exclude current user
                        if (userId != null && !userId.equals(currentUserId)) {
                            users.add(user);
                        }
                    }
                }

                listener.onUsersLoaded(users);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                listener.onError(databaseError.getMessage());
            }
        });
    }

    // Search users by username or phone number
    public static void searchUsers(String query, String currentUserId, OnUsersLoadedListener listener) {
        Query searchQuery = getUsersRef().orderByChild("username")
                .startAt(query)
                .endAt(query + "\uf8ff");

        searchQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<Map<String, Object>> users = new ArrayList<>();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Map<String, Object> user = (Map<String, Object>) snapshot.getValue();
                    if (user != null) {
                        String userId = (String) user.get("userId");

                        // Exclude current user
                        if (userId != null && !userId.equals(currentUserId)) {
                            users.add(user);
                        }
                    }
                }

                listener.onUsersLoaded(users);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                listener.onError(databaseError.getMessage());
            }
        });
    }

    // Get user by ID
    public interface OnUserLoadedListener {
        void onUserLoaded(Map<String, Object> user);
        void onError(String error);
    }

    public static void getUserById(String userId, OnUserLoadedListener listener) {
        getUsersRef().child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Map<String, Object> user = (Map<String, Object>) dataSnapshot.getValue();
                listener.onUserLoaded(user);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                listener.onError(databaseError.getMessage());
            }
        });
    }

    // Update user profile
    public interface OnProfileUpdateListener {
        void onSuccess();
        void onError(String error);
    }

    public static void updateUserProfile(String userId, Map<String, Object> updates, OnProfileUpdateListener listener) {
        getUsersRef().child(userId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // Update user status (online/offline)
    public static void updateUserStatus(String userId, boolean isOnline) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("isOnline", isOnline);
        updates.put("lastSeen", System.currentTimeMillis());

        getUsersRef().child(userId).updateChildren(updates);
    }

    // Check if username is available
    public interface OnUsernameCheckListener {
        void onAvailable();
        void onTaken();
        void onError(String error);
    }

    public static void checkUsernameAvailability(String username, String currentUserId, OnUsernameCheckListener listener) {
        Query query = getUsersRef().orderByChild("username").equalTo(username);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                boolean isTaken = false;

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Map<String, Object> user = (Map<String, Object>) snapshot.getValue();
                    if (user != null) {
                        String userId = (String) user.get("userId");

                        // Username is taken by another user
                        if (userId != null && !userId.equals(currentUserId)) {
                            isTaken = true;
                            break;
                        }
                    }
                }

                if (isTaken) {
                    listener.onTaken();
                } else {
                    listener.onAvailable();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                listener.onError(databaseError.getMessage());
            }
        });
    }
}