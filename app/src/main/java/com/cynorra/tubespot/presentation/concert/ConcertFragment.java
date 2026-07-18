package com.cynorra.tubespot.presentation.concert;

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

public class ConcertFragment extends Fragment {
    private ConcertViewModel viewModel;
    private ConcertAdapter adapter;
    private RecyclerView rvConcerts;
    private SwipeRefreshLayout swipeRefresh;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_concert, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ConcertViewModel.class);
        adapter = new ConcertAdapter();

        rvConcerts = view.findViewById(R.id.rvConcerts);
        if (rvConcerts != null) {
            int spanCount = getResources().getInteger(R.integer.grid_span_count);
            rvConcerts.setLayoutManager(new GridLayoutManager(getContext(), spanCount));
            rvConcerts.setAdapter(adapter);
        }

        swipeRefresh = view.findViewById(R.id.swipeRefreshConcerts);
        if (swipeRefresh != null) {
            swipeRefresh.setOnRefreshListener(() -> viewModel.loadConcerts());
        }

        viewModel.getConcertsLiveData().observe(getViewLifecycleOwner(), concerts -> adapter.setConcerts(concerts));

        viewModel.getLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            if (swipeRefresh != null && (isLoading == null || !isLoading)) {
                swipeRefresh.setRefreshing(false);
            }
        });

        viewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            if (error != null && getContext() != null) {
                Toast.makeText(getContext(), getString(R.string.concert_load_error), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.loadConcerts();
    }
}
