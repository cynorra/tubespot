package com.cynorra.tubespot.presentation.feed;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.User;
import com.google.android.material.imageview.ShapeableImageView;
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
        holder.tvName.setText(user.getName());
        holder.tvRole.setText(user.getRole() + " • " + user.getInstrument());
        
        TextView tvCurrentlyPlaying = holder.itemView.findViewById(R.id.tvCurrentlyPlaying);
        if (user.getCurrentlyPlaying() != null && !user.getCurrentlyPlaying().isEmpty()) {
            tvCurrentlyPlaying.setVisibility(View.VISIBLE);
            tvCurrentlyPlaying.setText("🎵 " + user.getCurrentlyPlaying());
        } else {
            tvCurrentlyPlaying.setVisibility(View.GONE);
        }

        String topArtistsStr = "Ortak: ";
        if (user.getTopArtists() != null && !user.getTopArtists().isEmpty()) {
            topArtistsStr += String.join(", ", user.getTopArtists());
        }
        holder.tvTopArtists.setText(topArtistsStr);

        if (user.getPhotoUrl() != null && !user.getPhotoUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(user.getPhotoUrl())
                    .into(holder.ivProfile);
        }

        holder.btnConnect.setOnClickListener(v -> {
            // Connect request logic goes here
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView ivProfile;
        TextView tvName;
        TextView tvRole;
        TextView tvTopArtists;
        Button btnConnect;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProfile = itemView.findViewById(R.id.ivProfile);
            tvName = itemView.findViewById(R.id.tvName);
            tvRole = itemView.findViewById(R.id.tvRole);
            tvTopArtists = itemView.findViewById(R.id.tvTopArtists);
            btnConnect = itemView.findViewById(R.id.btnConnect);
        }
    }
}

