package com.example.firebasechatapp.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.firebasechatapp.R;
import com.example.firebasechatapp.adapters.MessageAdapter;
import com.example.firebasechatapp.models.Chat;
import com.example.firebasechatapp.models.Message;
import com.example.firebasechatapp.models.User;
import com.example.firebasechatapp.utils.Constants;
import com.example.firebasechatapp.utils.PreferenceManager;
import com.example.firebasechatapp.utils.Utils;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private TextView tvUsername, tvStatus;
    private RecyclerView recyclerView;
    private EditText etMessage;
    private ImageButton btnSend;

    private MessageAdapter messageAdapter;
    private List<Message> messageList;
    private PreferenceManager prefManager;
    private DatabaseReference messagesRef, usersRef, chatsRef;

    private String receiverUserId;
    private String receiverUsername;
    private String chatId;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        initViews();
        setupRecyclerView();

        prefManager = new PreferenceManager(this);
        currentUserId = prefManager.getUserId();

        // Get receiver details from intent
        receiverUserId = getIntent().getStringExtra(Constants.EXTRA_USER_ID);
        receiverUsername = getIntent().getStringExtra(Constants.EXTRA_USERNAME);

        tvUsername.setText(receiverUsername);

        // Generate chat ID
        chatId = Utils.getChatId(currentUserId, receiverUserId);

        // Initialize Firebase references
        messagesRef = FirebaseDatabase.getInstance()
                .getReference(Constants.MESSAGES).child(chatId);
        usersRef = FirebaseDatabase.getInstance()
                .getReference(Constants.USERS);
        chatsRef = FirebaseDatabase.getInstance()
                .getReference(Constants.CHATS);

        loadReceiverStatus();
        loadMessages();

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage();
            }
        });
    }

    private void initViews() {
        tvUsername = findViewById(R.id.tvUsername);
        tvStatus = findViewById(R.id.tvStatus);
        recyclerView = findViewById(R.id.recyclerView);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
    }

    private void setupRecyclerView() {
        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messageList, currentUserId);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(messageAdapter);
    }

    private void loadReceiverStatus() {
        usersRef.child(receiverUserId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                User user = dataSnapshot.getValue(User.class);
                if (user != null) {
                    if (user.isOnline()) {
                        tvStatus.setText("Online");
                    } else {
                        tvStatus.setText("Last seen " +
                                Utils.getRelativeTime(user.getLastSeen()));
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    private void loadMessages() {
        messagesRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, String previousChildName) {
                Message message = dataSnapshot.getValue(Message.class);
                if (message != null) {
                    message.setMessageId(dataSnapshot.getKey());
                    messageList.add(message);
                    messageAdapter.notifyItemInserted(messageList.size() - 1);
                    recyclerView.scrollToPosition(messageList.size() - 1);

                    // Mark message as read if it's from the other user
                    if (message.getSenderId().equals(receiverUserId)) {
                        markMessageAsRead(message.getMessageId());
                    }
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, String previousChildName) {
                Message message = dataSnapshot.getValue(Message.class);
                if (message != null) {
                    message.setMessageId(dataSnapshot.getKey());
                    for (int i = 0; i < messageList.size(); i++) {
                        if (messageList.get(i).getMessageId().equals(message.getMessageId())) {
                            messageList.set(i, message);
                            messageAdapter.notifyItemChanged(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {}

            @Override
            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, String previousChildName) {}

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    private void sendMessage() {
        String messageText = etMessage.getText().toString().trim();

        if (messageText.isEmpty()) {
            return;
        }

        Message message = new Message(chatId, currentUserId, receiverUserId, messageText);

        String messageId = messagesRef.push().getKey();
        if (messageId != null) {
            message.setMessageId(messageId);

            messagesRef.child(messageId).setValue(message)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            etMessage.setText("");
                            updateChatInfo(messageText);
                        }
                    });
        }
    }

    private void updateChatInfo(String lastMessage) {
        Chat chat = new Chat(chatId, currentUserId, receiverUserId);
        chat.setLastMessage(lastMessage);
        chat.setLastMessageTimestamp(System.currentTimeMillis());

        chatsRef.child(chatId).setValue(chat);
    }

    private void markMessageAsRead(String messageId) {
        messagesRef.child(messageId).child("read").setValue(true);
    }
}