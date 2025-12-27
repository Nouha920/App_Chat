package com.example.firebasechatapp.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.firebasechatapp.R;
import com.example.firebasechatapp.models.User;
import com.example.firebasechatapp.utils.Utils;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> userList;
    private List<User> userListFull; // Pour la recherche
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserClick(User user);
    }

    public UserAdapter(List<User> userList, OnUserClickListener listener) {
        this.userList = userList;
        this.userListFull = new ArrayList<>(userList);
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
        User user = userList.get(position);

        // Username
        holder.tvUsername.setText(user.getUsername());

        // Phone number
        holder.tvPhoneNumber.setText(user.getPhoneNumber());

        // Avatar avec première lettre
        String firstLetter = user.getUsername().substring(0, 1).toUpperCase();
        holder.tvAvatar.setText(firstLetter);

        // Couleur aléatoire basée sur le username
        int color = getColorForUser(user.getUsername());
        holder.tvAvatar.setBackgroundColor(color);

        // Statut en ligne
        if (user.isOnline()) {
            holder.onlineIndicator.setVisibility(View.VISIBLE);
        } else {
            holder.onlineIndicator.setVisibility(View.GONE);
        }

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUserClick(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    // Filtrer la liste pour la recherche
    public void filter(String query) {
        userList.clear();

        if (query.isEmpty()) {
            userList.addAll(userListFull);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            for (User user : userListFull) {
                if (user.getUsername().toLowerCase().contains(lowerCaseQuery) ||
                        user.getPhoneNumber().contains(lowerCaseQuery)) {
                    userList.add(user);
                }
            }
        }
        notifyDataSetChanged();
    }

    // Mettre à jour la liste complète
    public void updateList(List<User> newList) {
        userList.clear();
        userList.addAll(newList);
        userListFull.clear();
        userListFull.addAll(newList);
        notifyDataSetChanged();
    }

    // Générer une couleur consistante basée sur le username
    private int getColorForUser(String username) {
        int[] colors = {
                Color.parseColor("#2196F3"), // Blue
                Color.parseColor("#4CAF50"), // Green
                Color.parseColor("#FF9800"), // Orange
                Color.parseColor("#9C27B0"), // Purple
                Color.parseColor("#F44336"), // Red
                Color.parseColor("#009688"), // Teal
                Color.parseColor("#FF5722"), // Deep Orange
                Color.parseColor("#3F51B5"), // Indigo
                Color.parseColor("#E91E63"), // Pink
                Color.parseColor("#00BCD4")  // Cyan
        };

        // Utiliser le hashCode pour une couleur consistante
        int index = Math.abs(username.hashCode()) % colors.length;
        return colors[index];
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvUsername, tvPhoneNumber, tvAvatar;
        View onlineIndicator;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvPhoneNumber = itemView.findViewById(R.id.tvPhoneNumber);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            onlineIndicator = itemView.findViewById(R.id.onlineIndicator);
        }
    }
}