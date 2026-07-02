package com.cynorra.tubespot.presentation.feed;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;

import com.cynorra.tubespot.R;

public class FeedFragment extends Fragment {
    private FeedViewModel viewModel;
    private FeedAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvFeed;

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

        viewModel.getUsersLiveData().observe(getViewLifecycleOwner(), users -> {
            adapter.setUsers(users);
            swipeRefresh.setRefreshing(false);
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
