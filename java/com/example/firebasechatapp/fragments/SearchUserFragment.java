package com.example.firebasechatapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebasechatapp.R;
import com.example.firebasechatapp.activities.ChatActivity;
import com.example.firebasechatapp.adapters.UserAdapter;
import com.example.firebasechatapp.models.User;
import com.example.firebasechatapp.utils.Constants;
import com.example.firebasechatapp.utils.PreferenceManager;
import com.example.firebasechatapp.utils.Utils;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SearchUserFragment extends Fragment {

    private EditText etSearch;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;

    private UserAdapter userAdapter;
    private List<User> userList;
    private DatabaseReference usersRef;
    private PreferenceManager prefManager;
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search_user, container, false);

        etSearch = view.findViewById(R.id.etSearch);
        recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);

        prefManager = new PreferenceManager(requireContext());
        currentUserId = prefManager.getUserId();
        usersRef = FirebaseDatabase.getInstance().getReference(Constants.USERS);

        setupRecyclerView();
        loadAllUsers();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchUsers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    private void setupRecyclerView() {
        userList = new ArrayList<>();
        userAdapter = new UserAdapter(userList, user -> openChatWithUser(user));

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(userAdapter);
    }

    private void loadAllUsers() {
        showLoading(true);

        usersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                userList.clear();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null && !user.getUserId().equals(currentUserId)) {
                        userList.add(user);
                    }
                }

                userAdapter.notifyDataSetChanged();
                showLoading(false);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                showLoading(false);
                Utils.showToast(requireContext(), "Failed to load users");
            }
        });
    }

    private void searchUsers(String query) {
        if (query.isEmpty()) {
            userAdapter.updateList(userList);
            return;
        }

        List<User> filteredList = new ArrayList<>();
        String lowerQuery = query.toLowerCase();

        for (User user : userList) {
            if (user.getUsername().toLowerCase().contains(lowerQuery) ||
                    user.getPhoneNumber().contains(query)) {
                filteredList.add(user);
            }
        }

        userAdapter.updateList(filteredList);
    }

    private void openChatWithUser(User user) {
        Intent intent = new Intent(requireContext(), ChatActivity.class);
        intent.putExtra(Constants.EXTRA_USER_ID, user.getUserId());
        intent.putExtra(Constants.EXTRA_USERNAME, user.getUsername());
        startActivity(intent);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}
