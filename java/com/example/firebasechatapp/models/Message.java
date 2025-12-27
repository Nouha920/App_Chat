package com.example.firebasechatapp.models;

public class Message {
    private String messageId;
    private String chatId;
    private String senderId;
    private String receiverId;
    private String messageText; // <--- champ texte du message
    private long timestamp;
    private boolean read;

    public Message() {} // Constructeur vide requis pour Firebase

    public Message(String chatId, String senderId, String receiverId, String messageText) {
        this.chatId = chatId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.messageText = messageText;
        this.timestamp = System.currentTimeMillis();
        this.read = false;
    }

    // Getters et setters
    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }

    public String getMessageText() { return messageText; } // <-- important
    public void setMessageText(String messageText) { this.messageText = messageText; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}
