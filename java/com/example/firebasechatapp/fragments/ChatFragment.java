package com.example.firebasechatapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebasechatapp.R;
import com.example.firebasechatapp.activities.ChatActivity;
import com.example.firebasechatapp.activities.SearchUserActivity;
import com.example.firebasechatapp.adapters.ChatAdapter;
import com.example.firebasechatapp.models.Chat;
import com.example.firebasechatapp.models.User;
import com.example.firebasechatapp.utils.Constants;
import com.example.firebasechatapp.utils.PreferenceManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatFragment extends Fragment {

    private RecyclerView recyclerView;
    private ChatAdapter chatAdapter;
    private List<Chat> chatList;
    private PreferenceManager prefManager;
    private DatabaseReference chatsRef;
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        FloatingActionButton fabNewChat = view.findViewById(R.id.fabNewChat);

        prefManager = new PreferenceManager(requireContext());
        currentUserId = prefManager.getUserId();

        fabNewChat.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), SearchUserActivity.class));
        });

        setupRecyclerView();
        loadChats();

        return view;
    }

    private void setupRecyclerView() {
        chatList = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatList, currentUserId, user -> {
            Intent intent = new Intent(requireContext(), ChatActivity.class);
            intent.putExtra(Constants.EXTRA_USER_ID, user.getUserId());
            intent.putExtra(Constants.EXTRA_USERNAME, user.getUsername());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(chatAdapter);
    }

    private void loadChats() {
        chatsRef = FirebaseDatabase.getInstance().getReference(Constants.CHATS);

        chatsRef.orderByChild("lastMessageTimestamp")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        chatList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Chat chat = ds.getValue(Chat.class);
                            if (chat != null && (chat.getUser1Id().equals(currentUserId) || chat.getUser2Id().equals(currentUserId))) {
                                chatList.add(chat);
                            }
                        }
                        Collections.reverse(chatList);
                        chatAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}
