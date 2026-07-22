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

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_MATCH = 1;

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
