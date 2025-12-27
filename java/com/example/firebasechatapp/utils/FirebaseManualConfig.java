package com.example.firebasechatapp.utils;

import android.content.Context;
import android.util.Log;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

public class FirebaseManualConfig {

    private static final String TAG = "FirebaseConfig";

    // Remplacer avec vos valeurs depuis Firebase Console
    private static final String API_KEY = "AIzaSy..."; // Clé API Web
    private static final String APP_ID = "1:...:android:..."; // ID de l'application
    private static final String PROJECT_ID = "your-project-id";
    private static final String DATABASE_URL = "https://your-project-id.firebaseio.com";
    private static final String STORAGE_BUCKET = "your-project-id.appspot.com";
    private static final String GCM_SENDER_ID = "..."; // ID de l'expéditeur Cloud Messaging

    public static void initializeFirebase(Context context) {
        try {
            // Vérifier si Firebase est déjà initialisé
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseOptions options = new FirebaseOptions.Builder()
                        .setApiKey(API_KEY)
                        .setApplicationId(APP_ID)
                        .setProjectId(PROJECT_ID)
                        .setDatabaseUrl(DATABASE_URL)
                        .setStorageBucket(STORAGE_BUCKET)
                        .setGcmSenderId(GCM_SENDER_ID)
                        .build();

                FirebaseApp.initializeApp(context, options, "FirebaseChatApp");
                Log.d(TAG, "Firebase initialisé manuellement avec succès");
            } else {
                Log.d(TAG, "Firebase déjà initialisé");
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur d'initialisation Firebase: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Méthode pour obtenir vos valeurs depuis le google-services.json
    public static void printConfigInfo() {
        Log.d(TAG, "=== Configuration Firebase ===");
        Log.d(TAG, "API_KEY: " + API_KEY.substring(0, Math.min(10, API_KEY.length())) + "...");
        Log.d(TAG, "APP_ID: " + APP_ID);
        Log.d(TAG, "PROJECT_ID: " + PROJECT_ID);
    }
}