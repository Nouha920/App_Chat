package com.example.firebasechatapp.utils;

import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

public class FirebaseConfig {

    private static final String API_KEY = "AIzaSyAB1rQdRurlRB_a19Aie2-V6oxoVuSs8KE"; // Votre clé API
    private static final String APP_ID = "1:881858515848:android:bbbf924cadd981bb12203d"; // Votre app ID
    private static final String PROJECT_ID = "881858515848";

    public static void initializeFirebase(Context context) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setApiKey(API_KEY)
                    .setApplicationId(APP_ID)
                    .setProjectId(PROJECT_ID)
                    .build();

            FirebaseApp.initializeApp(context, options, "FirebaseChatApp");
        }
    }
}