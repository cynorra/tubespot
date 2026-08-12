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

public class MatchAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int VIEW_TYPE_HEADER = 0;
    public static final int VIEW_TYPE_MATCH = 1;

    private List<MatchListItem> items = new ArrayList<>();
    private OnMatchClickListener listener;

    public interface OnMatchClickListener {
        void onMatchClick(Match match);
    }

    public void setOnMatchClickListener(OnMatchClickListener listener) {
        this.listener = listener;
    }

    public void setMatches(List<MatchListItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getType() == MatchListItem.Type.HEADER ? VIEW_TYPE_HEADER : VIEW_TYPE_MATCH;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADER) {
            return new HeaderViewHolder(inflater.inflate(R.layout.item_match_section_header, parent, false));
        }
        return new MatchViewHolder(inflater.inflate(R.layout.item_match, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MatchListItem item = items.get(position);
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).tvSectionHeader.setText(item.getHeaderTitle());
            return;
        }

        MatchViewHolder matchHolder = (MatchViewHolder) holder;
        Match match = item.getMatch();
        User otherUser = match.getOtherUser();
        matchHolder.tvMatchName.setText(otherUser != null ? otherUser.getName() : "");
        matchHolder.tvLastMessage.setText(match.getLastMessage());
        MotionUtils.countUpPercentage(matchHolder.tvMatchScore, match.getMatchScorePercentage(), R.string.match_score);

        if (otherUser != null && otherUser.getPhotoUrl() != null && !otherUser.getPhotoUrl().isEmpty()) {
            Glide.with(matchHolder.itemView.getContext())
                    .load(otherUser.getPhotoUrl())
                    .placeholder(R.drawable.ic_avatar_placeholder)
                    .into(matchHolder.ivMatchProfile);
        }

        if (otherUser != null && otherUser.getCurrentlyPlaying() != null && !otherUser.getCurrentlyPlaying().isEmpty()) {
            MotionUtils.startPulse(matchHolder.ivMatchProfile);
        } else {
            MotionUtils.stopPulse(matchHolder.ivMatchProfile);
        }

        if (otherUser != null && otherUser.getInstagramHandle() != null && !otherUser.getInstagramHandle().isEmpty()) {
            matchHolder.ivMatchInstagram.setVisibility(View.VISIBLE);
            matchHolder.ivMatchInstagram.setOnClickListener(v -> {
                String url = "https://instagram.com/" + otherUser.getInstagramHandle();
                v.getContext().startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)));
            });
        } else {
            matchHolder.ivMatchInstagram.setVisibility(View.GONE);
        }

        if (otherUser != null && otherUser.getTiktokHandle() != null && !otherUser.getTiktokHandle().isEmpty()) {
            matchHolder.ivMatchTikTok.setVisibility(View.VISIBLE);
            matchHolder.ivMatchTikTok.setOnClickListener(v -> {
                String url = "https://tiktok.com/@" + otherUser.getTiktokHandle();
                v.getContext().startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)));
            });
        } else {
            matchHolder.ivMatchTikTok.setVisibility(View.GONE);
        }

        matchHolder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMatchClick(match);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvSectionHeader;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSectionHeader = itemView.findViewById(R.id.tvSectionHeader);
        }
    }

    static class MatchViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView ivMatchProfile;
        TextView tvMatchName;
        TextView tvLastMessage;
        TextView tvMatchScore;
        android.widget.ImageView ivMatchInstagram;
        android.widget.ImageView ivMatchTikTok;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            ivMatchProfile = itemView.findViewById(R.id.ivMatchProfile);
            tvMatchName = itemView.findViewById(R.id.tvMatchName);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvMatchScore = itemView.findViewById(R.id.tvMatchScore);
            ivMatchInstagram = itemView.findViewById(R.id.ivMatchInstagram);
            ivMatchTikTok = itemView.findViewById(R.id.ivMatchTikTok);
            MotionUtils.attachPressScale(itemView);
            if (ivMatchInstagram != null) MotionUtils.attachPressScale(ivMatchInstagram);
            if (ivMatchTikTok != null) MotionUtils.attachPressScale(ivMatchTikTok);
        }
    }
}
