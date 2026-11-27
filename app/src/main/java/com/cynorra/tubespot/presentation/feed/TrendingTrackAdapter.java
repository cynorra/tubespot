package com.cynorra.tubespot.presentation.feed;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.DeezerTrack;
import com.cynorra.tubespot.util.AudioPreviewPlayer;
import com.cynorra.tubespot.util.MotionUtils;

import java.util.ArrayList;
import java.util.List;

public class TrendingTrackAdapter extends RecyclerView.Adapter<TrendingTrackAdapter.Holder> {

    public interface OnTrackClickListener {
        void onTrackClicked(DeezerTrack track);
    }

    private final List<DeezerTrack> items = new ArrayList<>();
    private final OnTrackClickListener listener;

    public TrendingTrackAdapter(OnTrackClickListener listener) {
        this.listener = listener;
    }

    public void setTracks(List<DeezerTrack> tracks) {
        items.clear();
        if (tracks != null) items.addAll(tracks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_trending_track, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        DeezerTrack t = items.get(position);
        h.tvTitle.setText(t.title);
        h.tvArtist.setText(t.artist);
        boolean playing = AudioPreviewPlayer.getInstance().isPlayingTrack(t.previewUrl);
        h.tvPlayBadge.setText(playing ? "⏸" : "▶");
        if (!t.coverUrl.isEmpty()) {
            Glide.with(h.itemView.getContext())
                    .load(t.coverUrl)
                    .placeholder(R.drawable.ic_nav_playlist)
                    .into(h.ivCover);
        } else {
            h.ivCover.setImageResource(R.drawable.ic_nav_playlist);
        }
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTrackClicked(t);
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView ivCover;
        final TextView tvTitle;
        final TextView tvArtist;
        final TextView tvPlayBadge;

        Holder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivTrendCover);
            tvTitle = itemView.findViewById(R.id.tvTrendTitle);
            tvArtist = itemView.findViewById(R.id.tvTrendArtist);
            tvPlayBadge = itemView.findViewById(R.id.tvTrendPlayBadge);
            MotionUtils.attachPressScale(itemView);
        }
    }
}
