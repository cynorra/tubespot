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
        this.posts = posts;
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
        holder.bind(posts.get(position));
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

        PostViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPostAuthorPhoto = itemView.findViewById(R.id.ivPostAuthorPhoto);
            tvPostAuthorName = itemView.findViewById(R.id.tvPostAuthorName);
            ivAdminBadge = itemView.findViewById(R.id.ivAdminBadge);
            tvPostLocation = itemView.findViewById(R.id.tvPostLocation);
            tvPostContent = itemView.findViewById(R.id.tvPostContent);
            com.cynorra.tubespot.util.MotionUtils.attachPressScale(itemView);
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
        }
    }
}
