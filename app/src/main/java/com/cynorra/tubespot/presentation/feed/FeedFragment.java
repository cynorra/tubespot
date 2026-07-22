package com.cynorra.tubespot.presentation.feed;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;

import com.cynorra.tubespot.R;
import com.cynorra.tubespot.presentation.chat.ChatFragment;
import com.cynorra.tubespot.util.MotionUtils;

public class FeedFragment extends Fragment {
    private FeedViewModel viewModel;
    private FeedAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvFeed;
    private ShimmerFrameLayout shimmerContainer;
    private View emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_feed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(FeedViewModel.class);
        adapter = new FeedAdapter();

        rvFeed = view.findViewById(R.id.rvFeed);
        rvFeed.setLayoutManager(new LinearLayoutManager(getContext()));
        rvFeed.setAdapter(adapter);

        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(() -> viewModel.loadUsers());

        shimmerContainer = view.findViewById(R.id.shimmerContainer);

        emptyState = view.findViewById(R.id.emptyState);
        TextView tvEmptyStateMessage = view.findViewById(R.id.tvEmptyStateMessage);
        if (tvEmptyStateMessage != null) {
            tvEmptyStateMessage.setText(R.string.empty_feed_message);
        }
        ImageView ivEmptyStateIcon = view.findViewById(R.id.ivEmptyStateIcon);
        if (ivEmptyStateIcon != null) {
            ivEmptyStateIcon.setImageResource(R.drawable.ic_nav_discover);
        }

        viewModel.getUsersLiveData().observe(getViewLifecycleOwner(), users -> {
            adapter.setUsers(users);
            boolean isEmpty = users != null && users.isEmpty();
            if (isEmpty && emptyState.getVisibility() != View.VISIBLE) {
                emptyState.setVisibility(View.VISIBLE);
                MotionUtils.revealIn(emptyState);
            } else if (!isEmpty) {
                emptyState.setVisibility(View.GONE);
            }
        });

        adapter.setOnConnectClickListener(user -> {
            if (getContext() == null) {
                return;
            }
            Bundle args = new Bundle();
            args.putString(ChatFragment.ARG_OTHER_USER_ID, user.getId());
            args.putString(ChatFragment.ARG_OTHER_USER_NAME, user.getName());
            args.putString(ChatFragment.ARG_OTHER_USER_PHOTO_URL, user.getPhotoUrl());
            NavHostFragment.findNavController(this).navigate(R.id.nav_chat, args, chatNavOptions());
        });

        viewModel.getLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            boolean isFirstLoad = adapter.getItemCount() == 0;
            if (isLoading && isFirstLoad) {
                shimmerContainer.setVisibility(View.VISIBLE);
                shimmerContainer.startShimmer();
            } else {
                shimmerContainer.stopShimmer();
                shimmerContainer.setVisibility(View.GONE);
            }
            if (!isLoading) {
                swipeRefresh.setRefreshing(false);
            }
        });

        viewModel.getErrorLiveData().observe(getViewLifecycleOwner(), message -> {
            if (getContext() != null) {
                Toast.makeText(getContext(), getString(R.string.feed_load_error), Toast.LENGTH_SHORT).show();
            }
        });

        // Initial load
        viewModel.loadUsers();

        // Load AdMob Banner
        AdView adViewFeed = view.findViewById(R.id.adViewFeed);
        if (adViewFeed != null) {
            AdRequest adRequest = new AdRequest.Builder().build();
            adViewFeed.loadAd(adRequest);
        }
    }

    private static NavOptions chatNavOptions() {
        return new NavOptions.Builder()
                .setEnterAnim(R.anim.fade_in_slide_up)
                .setExitAnim(android.R.anim.fade_out)
                .setPopEnterAnim(android.R.anim.fade_in)
                .setPopExitAnim(R.anim.fade_out_slide_down)
                .build();
    }
}
