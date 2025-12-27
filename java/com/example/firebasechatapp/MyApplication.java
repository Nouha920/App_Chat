package com.example.firebasechatapp;

import android.app.Application;
import com.example.firebasechatapp.utils.FirebaseManualConfig;

public class MyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Initialiser Firebase manuellement
        FirebaseManualConfig.initializeFirebase(this);
        FirebaseManualConfig.printConfigInfo();
    }
}