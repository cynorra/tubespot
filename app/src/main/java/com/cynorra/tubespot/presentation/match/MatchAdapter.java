package com.cynorra.tubespot.presentation.match;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.Match;
import com.cynorra.tubespot.domain.model.User;
import com.cynorra.tubespot.util.MotionUtils;
import com.google.android.material.imageview.ShapeableImageView;
import java.util.ArrayList;
import java.util.List;

public class MatchAdapter extends RecyclerView.Adapter<MatchAdapter.MatchViewHolder> {
    private List<Match> matches = new ArrayList<>();
    private OnMatchClickListener listener;

    public interface OnMatchClickListener {
        void onMatchClick(Match match);
    }

    public void setOnMatchClickListener(OnMatchClickListener listener) {
        this.listener = listener;
    }

    public void setMatches(List<Match> matches) {
        this.matches = matches;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_match, parent, false);
        return new MatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        Match match = matches.get(position);
        User otherUser = match.getOtherUser();
        holder.tvMatchName.setText(otherUser != null ? otherUser.getName() : "");
        holder.tvLastMessage.setText(match.getLastMessage());
        MotionUtils.countUpPercentage(holder.tvMatchScore, match.getMatchScorePercentage(), R.string.match_score);

        if (otherUser != null && otherUser.getPhotoUrl() != null && !otherUser.getPhotoUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(otherUser.getPhotoUrl())
                    .placeholder(R.drawable.ic_avatar_placeholder)
                    .into(holder.ivMatchProfile);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMatchClick(match);
            }
        });
    }

    @Override
    public int getItemCount() {
        return matches.size();
    }

    static class MatchViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView ivMatchProfile;
        TextView tvMatchName;
        TextView tvLastMessage;
        TextView tvMatchScore;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            ivMatchProfile = itemView.findViewById(R.id.ivMatchProfile);
            tvMatchName = itemView.findViewById(R.id.tvMatchName);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvMatchScore = itemView.findViewById(R.id.tvMatchScore);
            MotionUtils.attachPressScale(itemView);
        }
    }
}
