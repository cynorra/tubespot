package com.cynorra.tubespot.presentation.concert;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cynorra.tubespot.R;
import com.cynorra.tubespot.util.CountryUtil;
import com.cynorra.tubespot.util.MotionUtils;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.Locale;

public class ConcertFragment extends Fragment {
    private ConcertViewModel viewModel;
    private ConcertAdapter adapter;
    private RecyclerView rvConcerts;
    private SwipeRefreshLayout swipeRefresh;
    private ShimmerFrameLayout shimmerContainer;
    private View emptyState;
    
    private boolean isGlobal = false;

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
            swipeRefresh.setOnRefreshListener(this::fetchConcerts);
        }

        shimmerContainer = view.findViewById(R.id.shimmerContainerConcerts);
        emptyState = view.findViewById(R.id.emptyState);
        TextView tvEmptyStateMessage = view.findViewById(R.id.tvEmptyStateMessage);
        if (tvEmptyStateMessage != null) {
            tvEmptyStateMessage.setText(R.string.concert_empty_region);
        }
        ImageView ivEmptyStateIcon = view.findViewById(R.id.ivEmptyStateIcon);
        if (ivEmptyStateIcon != null) {
            ivEmptyStateIcon.setImageResource(R.drawable.ic_nav_concert);
        }
        
        MaterialButtonToggleGroup toggleGroupLocation = view.findViewById(R.id.toggleGroupLocation);
        if (toggleGroupLocation != null) {
            toggleGroupLocation.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (isChecked) {
                    isGlobal = (checkedId == R.id.btnGlobal);
                    fetchConcerts();
                }
            });
        }

        viewModel.getConcertsLiveData().observe(getViewLifecycleOwner(), concerts -> {
            adapter.setConcerts(concerts);
            if (emptyState != null) {
                boolean isEmpty = concerts == null || concerts.isEmpty();
                if (isEmpty && emptyState.getVisibility() != View.VISIBLE) {
                    emptyState.setVisibility(View.VISIBLE);
                    MotionUtils.revealIn(emptyState);
                } else if (!isEmpty) {
                    emptyState.setVisibility(View.GONE);
                }
            }
        });

        viewModel.getLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            boolean isFirstLoad = adapter.getItemCount() == 0;
            if (shimmerContainer != null) {
                if (Boolean.TRUE.equals(isLoading) && isFirstLoad) {
                    shimmerContainer.setVisibility(View.VISIBLE);
                    shimmerContainer.startShimmer();
                } else {
                    shimmerContainer.stopShimmer();
                    shimmerContainer.setVisibility(View.GONE);
                }
            }
            if (swipeRefresh != null && (isLoading == null || !isLoading)) {
                swipeRefresh.setRefreshing(false);
            }
        });

        viewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            if (error != null && getContext() != null) {
                Toast.makeText(getContext(), R.string.concert_load_error, Toast.LENGTH_SHORT).show();
            }
        });

        fetchConcerts();
    }
    
    private void fetchConcerts() {
        String countryCode = CountryUtil.getCountryCode(requireContext());
        if (countryCode.isEmpty()) countryCode = "TR";
        viewModel.loadConcerts(isGlobal, countryCode);
    }
}
