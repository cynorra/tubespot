package com.cynorra.tubespot.presentation.feed;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.Post;
import java.util.ArrayList;
import java.util.List;

public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.PostViewHolder> {

    private List<Post> posts = new ArrayList<>();

    public void setPosts(List<Post> posts) {
        this.posts = new ArrayList<>();
        if (posts != null) {
            for (Post post : posts) {
                if (!com.cynorra.tubespot.util.ModerationUtil.isBlocked(post.getAuthorId())) {
                    this.posts.add(post);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_feed_post, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        Post post = posts.get(position);
        holder.bind(post);
        View more = holder.itemView.findViewById(R.id.btnPostMore);
        String me = com.google.firebase.auth.FirebaseAuth.getInstance().getUid();
        more.setVisibility(post.getAuthorId() == null || post.getAuthorId().equals(me) ? View.GONE : View.VISIBLE);
        more.setOnClickListener(v -> com.cynorra.tubespot.util.ModerationUtil.showActions(v.getContext(), post.getAuthorId(),
                post.getAuthorName(), "post", post.getId(), post.getContent(),
                () -> setPosts(new ArrayList<>(this.posts))));
    }

    @Override
    public int getItemCount() {
        return posts != null ? posts.size() : 0;
    }

    static class PostViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPostAuthorPhoto;
        TextView tvPostAuthorName;
        ImageView ivAdminBadge;
        TextView tvPostLocation;
        TextView tvPostContent;
        android.widget.LinearLayout llLikeButton;
        ImageView ivLikeHeart;
        TextView tvLikeCount;
        View llAttachedTrack;
        ImageView ivPostTrackCover;
        TextView tvPostTrackTitle;
        TextView tvPostTrackArtist;
        TextView btnPostTrackPlay;
        private boolean isLiked = false;
        private int likeCount = 0;

        PostViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPostAuthorPhoto = itemView.findViewById(R.id.ivPostAuthorPhoto);
            tvPostAuthorName = itemView.findViewById(R.id.tvPostAuthorName);
            ivAdminBadge = itemView.findViewById(R.id.ivAdminBadge);
            tvPostLocation = itemView.findViewById(R.id.tvPostLocation);
            tvPostContent = itemView.findViewById(R.id.tvPostContent);
            llLikeButton = itemView.findViewById(R.id.llLikeButton);
            ivLikeHeart = itemView.findViewById(R.id.ivLikeHeart);
            tvLikeCount = itemView.findViewById(R.id.tvLikeCount);
            llAttachedTrack = itemView.findViewById(R.id.llAttachedTrack);
            ivPostTrackCover = itemView.findViewById(R.id.ivPostTrackCover);
            tvPostTrackTitle = itemView.findViewById(R.id.tvPostTrackTitle);
            tvPostTrackArtist = itemView.findViewById(R.id.tvPostTrackArtist);
            btnPostTrackPlay = itemView.findViewById(R.id.btnPostTrackPlay);
            com.cynorra.tubespot.util.MotionUtils.attachPressScale(itemView);
            if (llLikeButton != null) com.cynorra.tubespot.util.MotionUtils.attachPressScale(llLikeButton);
            if (llAttachedTrack != null) com.cynorra.tubespot.util.MotionUtils.attachPressScale(llAttachedTrack);
        }

        void bind(Post post) {
            tvPostAuthorName.setText(post.getAuthorName());
            tvPostContent.setText(post.getContent());
            
            if (post.isAdmin()) {
                ivAdminBadge.setVisibility(View.VISIBLE);
            } else {
                ivAdminBadge.setVisibility(View.GONE);
            }
            
            String timeAgo = "";
            if (post.getTimestamp() != null) {
                timeAgo = (String) DateUtils.getRelativeTimeSpanString(
                        post.getTimestamp().getTime(),
                        System.currentTimeMillis(),
                        DateUtils.MINUTE_IN_MILLIS);
            }
            tvPostLocation.setText(post.getCountryCode() + " • " + timeAgo);

            if (post.getAuthorPhotoUrl() != null && !post.getAuthorPhotoUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(post.getAuthorPhotoUrl())
                        .placeholder(R.drawable.ic_avatar_placeholder)
                        .into(ivPostAuthorPhoto);
            } else {
                ivPostAuthorPhoto.setImageResource(R.drawable.ic_avatar_placeholder);
            }

            if (llAttachedTrack != null) {
                boolean hasTrack = post.getTrackTitle() != null && !post.getTrackTitle().isEmpty()
                        && post.getTrackPreviewUrl() != null && !post.getTrackPreviewUrl().isEmpty();
                if (hasTrack) {
                    llAttachedTrack.setVisibility(View.VISIBLE);
                    tvPostTrackTitle.setText(post.getTrackTitle());
                    tvPostTrackArtist.setText(post.getTrackArtist() != null ? post.getTrackArtist() : "");
                    if (post.getTrackCoverUrl() != null && !post.getTrackCoverUrl().isEmpty()) {
                        Glide.with(itemView.getContext())
                                .load(post.getTrackCoverUrl())
                                .placeholder(R.drawable.ic_nav_playlist)
                                .into(ivPostTrackCover);
                    } else {
                        ivPostTrackCover.setImageResource(R.drawable.ic_nav_playlist);
                    }
                    com.cynorra.tubespot.domain.model.DeezerTrack dt = new com.cynorra.tubespot.domain.model.DeezerTrack(
                            post.getId(), post.getTrackTitle(), post.getTrackArtist(),
                            post.getTrackCoverUrl(), post.getTrackPreviewUrl(), "");
                    boolean playing = com.cynorra.tubespot.util.AudioPreviewPlayer.getInstance()
                            .isPlayingTrack(post.getTrackPreviewUrl());
                    btnPostTrackPlay.setText(playing ? "⏸" : "▶");
                    llAttachedTrack.setOnClickListener(v -> {
                        com.cynorra.tubespot.util.AudioPreviewPlayer.getInstance().toggle(dt);
                        boolean nowPlaying = com.cynorra.tubespot.util.AudioPreviewPlayer.getInstance()
                                .isPlayingTrack(post.getTrackPreviewUrl());
                        btnPostTrackPlay.setText(nowPlaying ? "⏸" : "▶");
                    });
                } else {
                    llAttachedTrack.setVisibility(View.GONE);
                }
            }

            if (llLikeButton != null) {
                // ViewHolders are recycled; start every post from the un-liked look instead of
                // inheriting the previous post's liked state.
                isLiked = false;
                likeCount = 0;
                ivLikeHeart.setColorFilter(android.graphics.Color.parseColor("#B3B3B3"));
                tvLikeCount.setTextColor(android.graphics.Color.parseColor("#B3B3B3"));
                tvLikeCount.setText(R.string.like_action);
                llLikeButton.setOnClickListener(v -> {
                    isLiked = !isLiked;
                    likeCount = isLiked ? likeCount + 1 : Math.max(0, likeCount - 1);
                    if (isLiked) {
                        ivLikeHeart.setColorFilter(android.graphics.Color.parseColor("#E1306C"));
                        tvLikeCount.setTextColor(android.graphics.Color.parseColor("#E1306C"));
                        tvLikeCount.setText(itemView.getContext().getString(R.string.like_count, likeCount));
                        com.cynorra.tubespot.util.MotionUtils.bounceSpring(ivLikeHeart);
                    } else {
                        ivLikeHeart.setColorFilter(android.graphics.Color.parseColor("#B3B3B3"));
                        tvLikeCount.setTextColor(android.graphics.Color.parseColor("#B3B3B3"));
                        tvLikeCount.setText(likeCount > 0 ? itemView.getContext().getString(R.string.like_count, likeCount) : itemView.getContext().getString(R.string.like_action));
                    }
                });
            }
        }
    }
}
