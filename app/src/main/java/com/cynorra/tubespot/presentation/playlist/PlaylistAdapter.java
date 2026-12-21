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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder> {

    public interface OnPlaylistInteractionListener {
        void onListenClicked(SharedPlaylist playlist);
        void onSubmitSongClicked(SharedPlaylist playlist);
        void onLikeClicked(SharedPlaylist playlist);
        void onCommentsClicked(SharedPlaylist playlist);
        void onFollowClicked(SharedPlaylist playlist);
        void onShareClicked(SharedPlaylist playlist);
    }

    private final List<SharedPlaylist> playlists = new ArrayList<>();
    private final Set<String> likedIds = new HashSet<>();
    private final Set<String> followedIds = new HashSet<>();
    private final OnPlaylistInteractionListener listener;

    public PlaylistAdapter(OnPlaylistInteractionListener listener) {
        this.listener = listener;
    }

    public void setPlaylists(List<SharedPlaylist> newPlaylists) {
        this.playlists.clear();
        if (newPlaylists != null) {
            for (SharedPlaylist playlist : newPlaylists) {
                if (!com.cynorra.tubespot.util.ModerationUtil.isBlocked(playlist.getCreatorId())) {
                    this.playlists.add(playlist);
                }
            }
        }
        notifyDataSetChanged();
    }

    /** Which playlists the current user already liked / follows (loaded by the fragment). */
    public void setUserState(Set<String> liked, Set<String> followed) {
        likedIds.clear();
        followedIds.clear();
        if (liked != null) likedIds.addAll(liked);
        if (followed != null) followedIds.addAll(followed);
        notifyDataSetChanged();
    }

    /** Optimistic local toggle; returns true if the playlist is now liked. */
    public boolean toggleLiked(String playlistId) {
        boolean now = !likedIds.remove(playlistId);
        if (now) likedIds.add(playlistId);
        notifyDataSetChanged();
        return now;
    }

    public boolean toggleFollowed(String playlistId) {
        boolean now = !followedIds.remove(playlistId);
        if (now) followedIds.add(playlistId);
        notifyDataSetChanged();
        return now;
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
        boolean liked = likedIds.contains(item.getId());
        boolean followed = followedIds.contains(item.getId());
        holder.bind(item, liked, followed, listener);
        View more = holder.itemView.findViewById(R.id.btnPlaylistMore);
        String me = com.google.firebase.auth.FirebaseAuth.getInstance().getUid();
        more.setVisibility(item.getCreatorId() == null || item.getCreatorId().equals(me) ? View.GONE : View.VISIBLE);
        more.setOnClickListener(v -> com.cynorra.tubespot.util.ModerationUtil.showActions(v.getContext(), item.getCreatorId(),
                item.getCreatorName(), "playlist", item.getId(), item.getTitle() + " - " + item.getDescription(),
                () -> setPlaylists(new java.util.ArrayList<>(this.playlists))));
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
        private final TextView tvLike;
        private final TextView tvComments;
        private final TextView tvFollow;
        private final TextView tvShare;

        PlaylistViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivCover);
            tvPlaylistTitle = itemView.findViewById(R.id.tvPlaylistTitle);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            tvCreator = itemView.findViewById(R.id.tvCreator);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnListen = itemView.findViewById(R.id.btnListen);
            btnSubmitSong = itemView.findViewById(R.id.btnSubmitSong);
            tvLike = itemView.findViewById(R.id.tvLike);
            tvComments = itemView.findViewById(R.id.tvComments);
            tvFollow = itemView.findViewById(R.id.tvFollow);
            tvShare = itemView.findViewById(R.id.tvShare);
        }

        void bind(SharedPlaylist playlist, boolean liked, boolean followed, OnPlaylistInteractionListener listener) {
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

            // Server counters (Cloud Function) lag behind the optimistic toggle; never show 0 for a liked item.
            int likes = Math.max(playlist.getLikeCount(), liked ? 1 : 0);
            tvLike.setText(itemView.getContext().getString(R.string.playlist_like_fmt, likes));
            tvLike.setAlpha(liked ? 1f : 0.6f);
            tvComments.setText(itemView.getContext().getString(R.string.playlist_comment_fmt, playlist.getCommentCount()));
            tvFollow.setText(followed ? R.string.playlist_following : R.string.playlist_follow);
            tvFollow.setAlpha(followed ? 0.6f : 1f);

            btnListen.setOnClickListener(v -> {
                if (listener != null) listener.onListenClicked(playlist);
            });
            btnSubmitSong.setOnClickListener(v -> {
                if (listener != null) listener.onSubmitSongClicked(playlist);
            });
            tvLike.setOnClickListener(v -> {
                if (listener != null) listener.onLikeClicked(playlist);
            });
            tvComments.setOnClickListener(v -> {
                if (listener != null) listener.onCommentsClicked(playlist);
            });
            tvFollow.setOnClickListener(v -> {
                if (listener != null) listener.onFollowClicked(playlist);
            });
            tvShare.setOnClickListener(v -> {
                if (listener != null) listener.onShareClicked(playlist);
            });
        }
    }
}
