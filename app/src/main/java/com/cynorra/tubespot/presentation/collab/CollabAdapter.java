package com.cynorra.tubespot.presentation.collab;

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
import com.cynorra.tubespot.util.MotionUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.imageview.ShapeableImageView;
import java.util.ArrayList;
import java.util.List;

public class CollabAdapter extends RecyclerView.Adapter<CollabAdapter.CollabViewHolder> {
    private List<User> collabs = new ArrayList<>();

    public void setCollabs(List<User> collabs) {
        this.collabs = collabs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CollabViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_collab, parent, false);
        return new CollabViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CollabViewHolder holder, int position) {
        User user = collabs.get(position);
        holder.tvCollabName.setText(user.getName());
        holder.chipRole.setText(user.getInstrument());
        
        String influencedBy = user.getTopArtists() != null && !user.getTopArtists().isEmpty()
                ? String.join(", ", user.getTopArtists()) : "";
        holder.tvCollabTopArtists.setText(holder.itemView.getContext().getString(R.string.collab_influenced_by, influencedBy));

        if (user.getPhotoUrl() != null && !user.getPhotoUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(user.getPhotoUrl())
                    .placeholder(R.drawable.ic_avatar_placeholder)
                    .into(holder.ivCollabProfile);
        }
    }

    @Override
    public int getItemCount() {
        return collabs.size();
    }

    static class CollabViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView ivCollabProfile;
        TextView tvCollabName;
        Chip chipRole;
        TextView tvCollabTopArtists;
        Button btnCollab;

        public CollabViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCollabProfile = itemView.findViewById(R.id.ivCollabProfile);
            tvCollabName = itemView.findViewById(R.id.tvCollabName);
            chipRole = itemView.findViewById(R.id.chipRole);
            tvCollabTopArtists = itemView.findViewById(R.id.tvCollabTopArtists);
            btnCollab = itemView.findViewById(R.id.btnCollab);
            MotionUtils.attachPressScale(itemView);
            MotionUtils.attachPressScale(btnCollab);
        }
    }
}
