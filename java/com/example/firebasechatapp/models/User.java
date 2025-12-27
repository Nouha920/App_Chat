package com.example.firebasechatapp.models;

public class User {
    private String userId;
    private String username;
    private String phoneNumber;
    private String fcmToken;
    private boolean online;
    private long lastSeen;
    private long createdAt;

    // Constructeur vide requis pour Firestore
    public User() {
    }

    // Constructeur avec paramètres
    public User(String userId, String username, String phoneNumber) {
        this.userId = userId;
        this.username = username;
        this.phoneNumber = phoneNumber;
        this.online = false;
        this.lastSeen = System.currentTimeMillis();
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getFcmToken() {
        return fcmToken;
    }

    public boolean isOnline() {
        return online;
    }

    public long getLastSeen() {
        return lastSeen;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public void setLastSeen(long lastSeen) {
        this.lastSeen = lastSeen;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", online=" + online +
                '}';
    }
}