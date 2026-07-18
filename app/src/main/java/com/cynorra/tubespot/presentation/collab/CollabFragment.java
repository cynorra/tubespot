package com.cynorra.tubespot.presentation.collab;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cynorra.tubespot.R;

public class CollabFragment extends Fragment {
    private CollabViewModel viewModel;
    private CollabAdapter adapter;
    private RecyclerView rvCollab;
    private SwipeRefreshLayout swipeRefresh;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_collab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(CollabViewModel.class);
        adapter = new CollabAdapter();

        rvCollab = view.findViewById(R.id.rvCollab);
        if (rvCollab != null) {
            int spanCount = getResources().getInteger(R.integer.grid_span_count);
            rvCollab.setLayoutManager(new GridLayoutManager(getContext(), spanCount));
            rvCollab.setAdapter(adapter);
        }

        swipeRefresh = view.findViewById(R.id.swipeRefreshCollab);
        if (swipeRefresh != null) {
            swipeRefresh.setOnRefreshListener(() -> viewModel.loadCollabs());
        }

        viewModel.getCollabsLiveData().observe(getViewLifecycleOwner(), collabs -> adapter.setCollabs(collabs));

        viewModel.getLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            if (swipeRefresh != null && (isLoading == null || !isLoading)) {
                swipeRefresh.setRefreshing(false);
            }
        });

        viewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            if (error != null && getContext() != null) {
                Toast.makeText(getContext(), getString(R.string.collab_load_error), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.loadCollabs();
    }
}
