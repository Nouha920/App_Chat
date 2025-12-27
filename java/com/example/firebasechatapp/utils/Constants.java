package com.example.firebasechatapp.utils;

public class Constants {
    // Firebase Realtime Database references
    public static final String USERS = "users";
    public static final String CHATS = "chats";
    public static final String MESSAGES = "messages";

    // Firestore Collections (si vous utilisez Firestore)
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_CHATS = "chats";
    public static final String COLLECTION_MESSAGES = "messages";

    // Intent extras
    public static final String EXTRA_USER_ID = "userId";
    public static final String EXTRA_USERNAME = "username";
    public static final String EXTRA_PHONE_NUMBER = "phoneNumber";
    public static final String EXTRA_CHAT_ID = "chatId";

    // SharedPreferences keys
    public static final String PREF_NAME = "FirebaseChatPrefs";
    public static final String KEY_USER_ID = "userId";
    public static final String KEY_USER_NAME = "username";
    public static final String KEY_PHONE_NUMBER = "phoneNumber";
    public static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    public static final String KEY_FCM_TOKEN = "fcmToken";  // ← AJOUTÉ

    // User fields
    public static final String FIELD_USER_ID = "userId";
    public static final String FIELD_USERNAME = "username";
    public static final String FIELD_PHONE_NUMBER = "phoneNumber";
    public static final String FIELD_FCM_TOKEN = "fcmToken";
    public static final String FIELD_ONLINE = "online";
    public static final String FIELD_LAST_SEEN = "lastSeen";
    // SharedPreferences keys

    // Intent extras
}