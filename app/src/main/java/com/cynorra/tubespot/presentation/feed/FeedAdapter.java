package com.cynorra.tubespot.presentation.feed;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.data.model.User;

import java.util.ArrayList;
import java.util.List;

public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.UserViewHolder> {
    private List<User> users = new ArrayList<>();

    public void setUsers(List<User> users) {
        this.users = users;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_card, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        holder.tvDisplayName.setText(user.getDisplayName() != null ? user.getDisplayName() : "Unknown");
        holder.tvCurrentlyPlaying.setText(user.getCurrentlyPlaying() != null ? "Listening: " + user.getCurrentlyPlaying() : "Offline");
        
        String topArtistsStr = "Top Artists: ";
        if (user.getTopArtists() != null && !user.getTopArtists().isEmpty()) {
            topArtistsStr += String.join(", ", user.getTopArtists());
        }
        holder.tvTopArtists.setText(topArtistsStr);

        if (user.getPhotoUrl() != null && !user.getPhotoUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(user.getPhotoUrl())
                    .circleCrop()
                    .into(holder.ivProfilePic);
        }

        holder.btnCollab.setOnClickListener(v -> {
            // Match request logic goes here
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProfilePic;
        TextView tvDisplayName;
        TextView tvCurrentlyPlaying;
        TextView tvTopArtists;
        Button btnCollab;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProfilePic = itemView.findViewById(R.id.ivProfilePic);
            tvDisplayName = itemView.findViewById(R.id.tvDisplayName);
            tvCurrentlyPlaying = itemView.findViewById(R.id.tvCurrentlyPlaying);
            tvTopArtists = itemView.findViewById(R.id.tvTopArtists);
            btnCollab = itemView.findViewById(R.id.btnCollab);
        }
    }
}
