package com.example.firebasechatapp.utils;

import android.util.Log;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class FirestoreHelper {

    private static final String TAG = "FirestoreHelper";
    private static FirebaseFirestore db;

    // Collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_CHATS = "chats";
    public static final String COLLECTION_MESSAGES = "messages";

    public static FirebaseFirestore getInstance() {
        if (db == null) {
            db = FirebaseFirestore.getInstance();
        }
        return db;
    }

    // Créer ou mettre à jour un utilisateur
    public static void createOrUpdateUser(String userId, Map<String, Object> userData) {
        getInstance().collection(COLLECTION_USERS)
                .document(userId)
                .set(userData, SetOptions.merge())
                .addOnSuccessListener(aVoid ->
                        Log.d(TAG, "User document successfully written!"))
                .addOnFailureListener(e ->
                        Log.w(TAG, "Error writing user document", e));
    }

    // Récupérer un utilisateur par son ID
    public interface OnUserLoadedListener {
        void onUserLoaded(Map<String, Object> user);
        void onError(String error);
    }

    public static void getUserById(String userId, OnUserLoadedListener listener) {
        getInstance().collection(COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            listener.onUserLoaded(document.getData());
                        } else {
                            listener.onError("User not found");
                        }
                    } else {
                        listener.onError(task.getException().getMessage());
                    }
                });
    }

    // Récupérer tous les utilisateurs (sauf l'utilisateur courant)
    public interface OnUsersLoadedListener {
        void onUsersLoaded(List<Map<String, Object>> users);
        void onError(String error);
    }

    public static void getAllUsers(String currentUserId, OnUsersLoadedListener listener) {
        getInstance().collection(COLLECTION_USERS)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Map<String, Object>> users = new ArrayList<>();
                        for (DocumentSnapshot document : task.getResult()) {
                            Map<String, Object> user = document.getData();
                            if (user != null) {
                                String userId = (String) user.get("userId");
                                if (!currentUserId.equals(userId)) {
                                    users.add(user);
                                }
                            }
                        }
                        listener.onUsersLoaded(users);
                    } else {
                        listener.onError(task.getException().getMessage());
                    }
                });
    }

    // Rechercher des utilisateurs par nom
    public static void searchUsersByName(String query, OnUsersLoadedListener listener) {
        getInstance().collection(COLLECTION_USERS)
                .whereGreaterThanOrEqualTo("username", query)
                .whereLessThanOrEqualTo("username", query + "\uf8ff")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Map<String, Object>> users = new ArrayList<>();
                        for (DocumentSnapshot document : task.getResult()) {
                            users.add(document.getData());
                        }
                        listener.onUsersLoaded(users);
                    } else {
                        listener.onError(task.getException().getMessage());
                    }
                });
    }

    // Mettre à jour le statut en ligne/hors ligne
    public static void updateUserStatus(String userId, boolean isOnline) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("isOnline", isOnline);
        updates.put("lastSeen", FieldValue.serverTimestamp());

        getInstance().collection(COLLECTION_USERS)
                .document(userId)
                .update(updates);
    }

    // Créer ou récupérer un chat
    public static void getOrCreateChat(String userId1, String userId2, OnChatCreatedListener listener) {
        String chatId = Utils.getChatId(userId1, userId2);

        getInstance().collection(COLLECTION_CHATS)
                .document(chatId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            listener.onChatCreated(chatId, true); // Chat exists
                        } else {
                            // Créer un nouveau chat
                            Map<String, Object> chatData = new HashMap<>();
                            chatData.put("chatId", chatId);
                            chatData.put("participants", new String[]{userId1, userId2});
                            chatData.put("createdAt", FieldValue.serverTimestamp());
                            chatData.put("lastMessage", "");
                            chatData.put("lastMessageTime", FieldValue.serverTimestamp());

                            getInstance().collection(COLLECTION_CHATS)
                                    .document(chatId)
                                    .set(chatData)
                                    .addOnSuccessListener(aVoid ->
                                            listener.onChatCreated(chatId, false)) // New chat
                                    .addOnFailureListener(e ->
                                            listener.onError(e.getMessage()));
                        }
                    } else {
                        listener.onError(task.getException().getMessage());
                    }
                });
    }

    public interface OnChatCreatedListener {
        void onChatCreated(String chatId, boolean exists);
        void onError(String error);
    }

    // Envoyer un message
    public static void sendMessage(String chatId, String senderId, String messageText) {
        Map<String, Object> message = new HashMap<>();
        message.put("messageId", System.currentTimeMillis() + "_" + senderId);
        message.put("chatId", chatId);
        message.put("senderId", senderId);
        message.put("message", messageText);
        message.put("timestamp", FieldValue.serverTimestamp());
        message.put("isRead", false);

        // Ajouter le message à la sous-collection
        getInstance().collection(COLLECTION_CHATS)
                .document(chatId)
                .collection(COLLECTION_MESSAGES)
                .add(message)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Message sent: " + documentReference.getId());

                    // Mettre à jour les infos du chat
                    Map<String, Object> chatUpdate = new HashMap<>();
                    chatUpdate.put("lastMessage", messageText);
                    chatUpdate.put("lastMessageTime", FieldValue.serverTimestamp());
                    chatUpdate.put("lastSenderId", senderId);

                    getInstance().collection(COLLECTION_CHATS)
                            .document(chatId)
                            .update(chatUpdate);
                })
                .addOnFailureListener(e ->
                        Log.w(TAG, "Error sending message", e));
    }

    // Récupérer les messages d'un chat
    public interface OnMessagesLoadedListener {
        void onMessagesLoaded(List<Map<String, Object>> messages);
        void onError(String error);
    }

    public static void getChatMessages(String chatId, OnMessagesLoadedListener listener) {
        getInstance().collection(COLLECTION_CHATS)
                .document(chatId)
                .collection(COLLECTION_MESSAGES)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        listener.onError(error.getMessage());
                        return;
                    }

                    if (value != null) {
                        List<Map<String, Object>> messages = new ArrayList<>();
                        for (DocumentSnapshot document : value.getDocuments()) {
                            messages.add(document.getData());
                        }
                        listener.onMessagesLoaded(messages);
                    }
                });
    }

    // Récupérer les chats d'un utilisateur
    public interface OnChatsLoadedListener {
        void onChatsLoaded(List<Map<String, Object>> chats);
        void onError(String error);
    }

    public static void getUserChats(String userId, OnChatsLoadedListener listener) {
        getInstance().collection(COLLECTION_CHATS)
                .whereArrayContains("participants", userId)
                .orderBy("lastMessageTime", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        listener.onError(error.getMessage());
                        return;
                    }

                    if (value != null) {
                        List<Map<String, Object>> chats = new ArrayList<>();
                        for (DocumentSnapshot document : value.getDocuments()) {
                            Map<String, Object> chat = document.getData();
                            if (chat != null) {
                                // Récupérer les infos des participants
                                String[] participants = (String[]) chat.get("participants");
                                String otherUserId = getOtherParticipant(participants, userId);

                                // Récupérer les infos de l'autre utilisateur
                                getUserById(otherUserId, new OnUserLoadedListener() {
                                    @Override
                                    public void onUserLoaded(Map<String, Object> user) {
                                        chat.put("otherUser", user);
                                        chats.add(chat);
                                        listener.onChatsLoaded(chats);
                                    }

                                    @Override
                                    public void onError(String error) {
                                        chat.put("otherUser", null);
                                        chats.add(chat);
                                        listener.onChatsLoaded(chats);
                                    }
                                });
                            }
                        }
                    }
                });
    }

    private static String getOtherParticipant(String[] participants, String currentUserId) {
        for (String participant : participants) {
            if (!participant.equals(currentUserId)) {
                return participant;
            }
        }
        return "";
    }

    // Marquer les messages comme lus
    public static void markMessagesAsRead(String chatId, String currentUserId) {
        getInstance().collection(COLLECTION_CHATS)
                .document(chatId)
                .collection(COLLECTION_MESSAGES)
                .whereEqualTo("senderId", currentUserId)
                .whereEqualTo("isRead", false)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (DocumentSnapshot document : task.getResult()) {
                            document.getReference().update("isRead", true);
                        }
                    }
                });
    }
}