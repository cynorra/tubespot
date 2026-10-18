package com.cynorra.tubespot.presentation.collab;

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
import com.cynorra.tubespot.util.MotionUtils;
import com.facebook.shimmer.ShimmerFrameLayout;

public class CollabFragment extends Fragment {
    private CollabViewModel viewModel;
    private CollabAdapter adapter;
    private RecyclerView rvCollab;
    private SwipeRefreshLayout swipeRefresh;
    private ShimmerFrameLayout shimmerContainer;
    private View emptyState;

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

        com.google.android.material.chip.ChipGroup cgInstrumentFilter = view.findViewById(R.id.cgInstrumentFilter);
        if (cgInstrumentFilter != null) {
            cgInstrumentFilter.setOnCheckedChangeListener((group, checkedId) -> {
                com.google.android.material.chip.Chip chip = view.findViewById(checkedId);
                if (chip != null && chip.getTag() != null) {
                    viewModel.filterByInstrument(chip.getTag().toString());
                } else {
                    // Chip was un-selected: show everyone again.
                    viewModel.filterByInstrument(null);
                }
            });
        }

        swipeRefresh = view.findViewById(R.id.swipeRefreshCollab);
        if (swipeRefresh != null) {
            swipeRefresh.setOnRefreshListener(() -> viewModel.loadCollabs());
        }

        shimmerContainer = view.findViewById(R.id.shimmerContainerCollab);

        emptyState = view.findViewById(R.id.emptyState);
        TextView tvEmptyStateMessage = view.findViewById(R.id.tvEmptyStateMessage);
        if (tvEmptyStateMessage != null) {
            tvEmptyStateMessage.setText(R.string.empty_collab_message);
        }
        ImageView ivEmptyStateIcon = view.findViewById(R.id.ivEmptyStateIcon);
        if (ivEmptyStateIcon != null) {
            ivEmptyStateIcon.setImageResource(R.drawable.ic_nav_collab);
        }

        viewModel.getCollabsLiveData().observe(getViewLifecycleOwner(), collabs -> {
            adapter.setCollabs(collabs);
            if (emptyState != null) {
                boolean isEmpty = collabs != null && collabs.isEmpty();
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
                Toast.makeText(getContext(), getString(R.string.collab_load_error), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.loadCollabs();
    }
}
