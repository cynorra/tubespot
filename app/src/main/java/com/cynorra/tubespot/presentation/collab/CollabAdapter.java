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
    public interface OnCollabClickListener {
        void onCollabClick(User user);
    }

    private List<User> collabs = new ArrayList<>();
    private OnCollabClickListener collabClickListener;

    public void setOnCollabClickListener(OnCollabClickListener listener) {
        this.collabClickListener = listener;
    }

    public void setCollabs(List<User> collabs) {
        this.collabs = new java.util.ArrayList<>();
        if (collabs != null) {
            for (User user : collabs) {
                if (!com.cynorra.tubespot.util.ModerationUtil.isBlocked(user.getId())) {
                    this.collabs.add(user);
                }
            }
        }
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
        holder.chipRole.setText(com.cynorra.tubespot.util.RoleUtils.getLocalizedInstrument(holder.itemView.getContext(), user.getInstrument()));
        
        String influencedBy = user.getTopArtists() != null && !user.getTopArtists().isEmpty()
                ? String.join(", ", user.getTopArtists()) : "";
        holder.tvCollabTopArtists.setText(holder.itemView.getContext().getString(R.string.collab_influenced_by, influencedBy));

        if (user.getPhotoUrl() != null && !user.getPhotoUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(user.getPhotoUrl())
                    .placeholder(R.drawable.ic_avatar_placeholder)
                    .into(holder.ivCollabProfile);
        }

        if (user.getCurrentlyPlaying() != null && !user.getCurrentlyPlaying().isEmpty()) {
            com.cynorra.tubespot.util.MotionUtils.startPulse(holder.ivCollabProfile);
        } else {
            com.cynorra.tubespot.util.MotionUtils.stopPulse(holder.ivCollabProfile);
        }

        if (user.getInstagramHandle() != null && !user.getInstagramHandle().isEmpty()) {
            holder.ivCollabInstagram.setVisibility(View.VISIBLE);
            holder.ivCollabInstagram.setOnClickListener(v -> {
                String url = "https://instagram.com/" + user.getInstagramHandle();
                v.getContext().startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)));
            });
        } else {
            holder.ivCollabInstagram.setVisibility(View.GONE);
        }

        if (user.getTiktokHandle() != null && !user.getTiktokHandle().isEmpty()) {
            holder.ivCollabTikTok.setVisibility(View.VISIBLE);
            holder.ivCollabTikTok.setOnClickListener(v -> {
                String url = "https://tiktok.com/@" + user.getTiktokHandle();
                v.getContext().startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)));
            });
        } else {
            holder.ivCollabTikTok.setVisibility(View.GONE);
        }

        if (holder.btnCollab != null) {
            holder.btnCollab.setOnClickListener(v -> {
                if (collabClickListener != null) {
                    collabClickListener.onCollabClick(user);
                }
            });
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
        android.widget.ImageView ivCollabInstagram;
        android.widget.ImageView ivCollabTikTok;

        public CollabViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCollabProfile = itemView.findViewById(R.id.ivCollabProfile);
            tvCollabName = itemView.findViewById(R.id.tvCollabName);
            chipRole = itemView.findViewById(R.id.chipRole);
            tvCollabTopArtists = itemView.findViewById(R.id.tvCollabTopArtists);
            btnCollab = itemView.findViewById(R.id.btnCollab);
            ivCollabInstagram = itemView.findViewById(R.id.ivCollabInstagram);
            ivCollabTikTok = itemView.findViewById(R.id.ivCollabTikTok);
            MotionUtils.attachPressScale(itemView);
            MotionUtils.attachPressScale(btnCollab);
            if (ivCollabInstagram != null) MotionUtils.attachPressScale(ivCollabInstagram);
            if (ivCollabTikTok != null) MotionUtils.attachPressScale(ivCollabTikTok);
        }
    }
}
