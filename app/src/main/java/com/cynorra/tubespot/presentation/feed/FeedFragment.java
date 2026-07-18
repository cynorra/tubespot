package com.cynorra.tubespot.presentation.feed;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.widget.Toast;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;

import com.cynorra.tubespot.R;
import com.cynorra.tubespot.presentation.chat.ChatFragment;

public class FeedFragment extends Fragment {
    private FeedViewModel viewModel;
    private FeedAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvFeed;
    private View shimmerContainer;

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

        viewModel.getUsersLiveData().observe(getViewLifecycleOwner(), users -> adapter.setUsers(users));

        adapter.setOnConnectClickListener(user -> {
            if (getContext() == null) {
                return;
            }
            Bundle args = new Bundle();
            args.putString(ChatFragment.ARG_OTHER_USER_ID, user.getId());
            args.putString(ChatFragment.ARG_OTHER_USER_NAME, user.getName());
            args.putString(ChatFragment.ARG_OTHER_USER_PHOTO_URL, user.getPhotoUrl());
            NavHostFragment.findNavController(this).navigate(R.id.nav_chat, args);
        });

        viewModel.getLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            boolean isFirstLoad = adapter.getItemCount() == 0;
            if (isLoading && isFirstLoad) {
                shimmerContainer.setVisibility(View.VISIBLE);
                shimmerContainer.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.shimmer));
            } else {
                shimmerContainer.clearAnimation();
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
}
