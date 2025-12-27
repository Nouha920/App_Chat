package com.example.firebasechatapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebasechatapp.R;
import com.example.firebasechatapp.utils.Utils;

import java.util.List;
import java.util.Map;

public class AllUsersAdapter extends RecyclerView.Adapter<AllUsersAdapter.UserViewHolder> {

    private List<Map<String, Object>> users;
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserClick(Map<String, Object> user);
        void onUserLongClick(Map<String, Object> user);
    }

    public AllUsersAdapter(List<Map<String, Object>> users, OnUserClickListener listener) {
        this.users = users;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        Map<String, Object> user = users.get(position);
        holder.bind(user);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUserClick(user);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onUserLongClick(user);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public void updateList(List<Map<String, Object>> newUsers) {
        users.clear();
        users.addAll(newUsers);
        notifyDataSetChanged();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        private TextView tvUsername, tvPhone, tvStatus;
        private ImageView ivProfile, ivOnlineStatus;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvPhone = itemView.findViewById(R.id.tvPhoneNumber);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            ivOnlineStatus = itemView.findViewById(R.id.onlineIndicator);
        }

        public void bind(Map<String, Object> user) {
            String username = (String) user.get("username");
            String phoneNumber = (String) user.get("phoneNumber");
            Boolean isOnline = (Boolean) user.get("isOnline");
            Long lastSeen = (Long) user.get("lastSeen");
            String status = (String) user.get("status");

            // Set username
            tvUsername.setText(username != null ? username : "Unknown");

            // Format and set phone number
            if (phoneNumber != null) {
                tvPhone.setText(Utils.parsePhoneForDisplay(phoneNumber));
            } else {
                tvPhone.setText("");
            }

            // Set status or last seen
            if (isOnline != null && isOnline) {
                tvStatus.setText("En ligne");
                ivOnlineStatus.setVisibility(View.VISIBLE);
            } else if (lastSeen != null) {
                tvStatus.setText(Utils.getStatusText(lastSeen));
                ivOnlineStatus.setVisibility(View.INVISIBLE);
            } else {
                tvStatus.setText("Hors ligne");
                ivOnlineStatus.setVisibility(View.INVISIBLE);
            }

            // Set status message if available
            if (status != null && !status.isEmpty()) {
                tvStatus.setText(status);
            }


        }
    }
}