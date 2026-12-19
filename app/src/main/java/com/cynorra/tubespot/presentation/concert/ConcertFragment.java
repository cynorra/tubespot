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
import com.cynorra.tubespot.domain.model.Concert;
import com.cynorra.tubespot.util.ConcertCheckInManager;
import com.cynorra.tubespot.util.ShareCardUtil;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import androidx.appcompat.app.AlertDialog;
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
    private Runnable stopStatsListener;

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

        adapter.setOnCheckInClickListener(this::showVibeDialog);

        viewModel.getConcertsLiveData().observe(getViewLifecycleOwner(), concerts -> {
            adapter.setConcerts(concerts);
            restartStatsListener(concerts);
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (stopStatsListener != null) {
            stopStatsListener.run();
            stopStatsListener = null;
        }
    }

    private void restartStatsListener(java.util.List<Concert> concerts) {
        if (stopStatsListener != null) {
            stopStatsListener.run();
            stopStatsListener = null;
        }
        if (concerts == null || concerts.isEmpty() || ConcertCheckInManager.currentUid() == null) return;
        stopStatsListener = ConcertCheckInManager.listen(concerts, stats -> {
            if (isAdded() && adapter != null) adapter.setStats(stats);
        });
    }

    private void showVibeDialog(Concert concert, ConcertCheckInManager.Stats stats) {
        if (getContext() == null) return;
        if (ConcertCheckInManager.currentUid() == null) {
            Toast.makeText(getContext(), R.string.concert_checkin_login, Toast.LENGTH_SHORT).show();
            return;
        }
        final boolean alreadyIn = stats != null && stats.myVibe != null;

        View content = LayoutInflater.from(getContext()).inflate(R.layout.dialog_concert_vibe, null);
        ChipGroup group = content.findViewById(R.id.chipGroupVibe);
        android.widget.EditText etNote = content.findViewById(R.id.etVibeNote);
        String[] labels = getResources().getStringArray(R.array.concert_vibe_labels);
        int preselect = alreadyIn ? ConcertCheckInManager.vibeIndex(stats.myVibe) : 0;
        for (int i = 0; i < ConcertCheckInManager.VIBE_KEYS.length; i++) {
            Chip chip = new Chip(getContext());
            chip.setId(View.generateViewId());
            chip.setText(ConcertCheckInManager.VIBE_EMOJI[i] + " " + labels[i]);
            chip.setCheckable(true);
            chip.setTag(i);
            group.addView(chip);
            if (i == Math.max(preselect, 0)) chip.setChecked(true);
        }

        AlertDialog.Builder b = new AlertDialog.Builder(getContext())
                .setTitle(getString(R.string.concert_vibe_title, concert.getName()))
                .setView(content)
                .setPositiveButton(R.string.concert_vibe_save, (d, w) -> {
                    int idx = 0;
                    Chip sel = group.findViewById(group.getCheckedChipId());
                    if (sel != null && sel.getTag() instanceof Integer) idx = (Integer) sel.getTag();
                    final int vibeIdx = idx;
                    ConcertCheckInManager.checkIn(concert, ConcertCheckInManager.VIBE_KEYS[vibeIdx],
                            etNote.getText().toString(), ok -> {
                                if (!isAdded() || getView() == null) return;
                                if (ok) {
                                    Snackbar.make(requireView(),
                                            getString(R.string.concert_checked_in, concert.getName()),
                                            Snackbar.LENGTH_LONG)
                                            .setAction(R.string.concert_share, v -> shareCheckIn(concert, vibeIdx))
                                            .show();
                                } else {
                                    Toast.makeText(getContext(), R.string.concert_checkin_failed, Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton(android.R.string.cancel, null);
        if (alreadyIn) {
            b.setNeutralButton(R.string.concert_vibe_leave, (d, w) ->
                    ConcertCheckInManager.leave(concert, ok -> {
                        if (!ok && isAdded()) {
                            Toast.makeText(getContext(), R.string.concert_checkin_failed, Toast.LENGTH_SHORT).show();
                        }
                    }));
        }
        b.show();
    }

    private void shareCheckIn(Concert concert, int vibeIdx) {
        if (getContext() == null) return;
        String[] labels = getResources().getStringArray(R.array.concert_vibe_labels);
        String venueDate = (concert.getVenue() != null ? concert.getVenue() : "")
                + (concert.getDate() != null && !concert.getDate().isEmpty() ? "  \u2022  " + concert.getDate() : "");
        ShareCardUtil.share(getContext(), ShareCardUtil.KIND_CONCERT, ConcertCheckInManager.currentUid(),
                getString(R.string.concert_card_kicker),
                concert.getName() != null ? concert.getName() : "",
                new String[]{venueDate.trim(),
                        getString(R.string.concert_card_vibe, ConcertCheckInManager.VIBE_EMOJI[vibeIdx], labels[vibeIdx])});
    }
}
