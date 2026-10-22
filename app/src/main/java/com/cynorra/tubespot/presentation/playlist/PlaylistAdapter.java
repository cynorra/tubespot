package com.cynorra.tubespot.presentation.playlist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.SharedPlaylist;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder> {

    public interface OnPlaylistInteractionListener {
        void onListenClicked(SharedPlaylist playlist);
        void onSubmitSongClicked(SharedPlaylist playlist);
    }

    private final List<SharedPlaylist> playlists = new ArrayList<>();
    private final OnPlaylistInteractionListener listener;

    public PlaylistAdapter(OnPlaylistInteractionListener listener) {
        this.listener = listener;
    }

    public void setPlaylists(List<SharedPlaylist> newPlaylists) {
        this.playlists.clear();
        if (newPlaylists != null) {
            this.playlists.addAll(newPlaylists);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlaylistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shared_playlist, parent, false);
        return new PlaylistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaylistViewHolder holder, int position) {
        SharedPlaylist item = playlists.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return playlists.size();
    }

    static class PlaylistViewHolder extends RecyclerView.ViewHolder {
        private final ShapeableImageView ivCover;
        private final TextView tvPlaylistTitle;
        private final TextView tvGenre;
        private final TextView tvCreator;
        private final TextView tvDescription;
        private final MaterialButton btnListen;
        private final MaterialButton btnSubmitSong;

        PlaylistViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivCover);
            tvPlaylistTitle = itemView.findViewById(R.id.tvPlaylistTitle);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            tvCreator = itemView.findViewById(R.id.tvCreator);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnListen = itemView.findViewById(R.id.btnListen);
            btnSubmitSong = itemView.findViewById(R.id.btnSubmitSong);
        }

        void bind(SharedPlaylist playlist, OnPlaylistInteractionListener listener) {
            tvPlaylistTitle.setText(playlist.getTitle());
            tvGenre.setText(playlist.getGenre() != null && !playlist.getGenre().isEmpty() ? playlist.getGenre() : "Müzik");
            tvCreator.setText("Küratör: " + (playlist.getCreatorName() != null ? playlist.getCreatorName() : "Anonim"));
            
            if (playlist.getDescription() != null && !playlist.getDescription().isEmpty()) {
                tvDescription.setVisibility(View.VISIBLE);
                tvDescription.setText(playlist.getDescription());
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            if (playlist.getCoverImageUrl() != null && !playlist.getCoverImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(playlist.getCoverImageUrl())
                        .placeholder(R.drawable.ic_nav_playlist)
                        .into(ivCover);
            } else {
                ivCover.setImageResource(R.drawable.ic_nav_playlist);
            }

            btnListen.setOnClickListener(v -> {
                if (listener != null) listener.onListenClicked(playlist);
            });

            btnSubmitSong.setOnClickListener(v -> {
                if (listener != null) listener.onSubmitSongClicked(playlist);
            });
        }
    }
}
