package com.cynorra.tubespot.presentation.feed;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.data.remote.DeezerCatalogService;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.domain.model.DeezerTrack;
import com.cynorra.tubespot.domain.model.Post;
import com.cynorra.tubespot.domain.model.User;
import com.cynorra.tubespot.presentation.profile.ProfileViewModel;
import com.cynorra.tubespot.util.AudioPreviewPlayer;
import com.cynorra.tubespot.util.CountryUtil;
import com.cynorra.tubespot.util.CustomToastUtil;
import com.cynorra.tubespot.util.MotionUtils;
import com.cynorra.tubespot.util.PointsManager;
import com.cynorra.tubespot.util.ProfanityFilterUtil;
import com.cynorra.tubespot.util.StreakManager;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FieldValue;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FeedFragment extends Fragment {
    private FeedViewModel viewModel;
    private ProfileViewModel profileViewModel;
    private FeedAdapter adapter;
    private TrendingTrackAdapter trendingAdapter;
    private SwipeRefreshLayout swipeRefresh;
    private ShimmerFrameLayout shimmerContainer;
    private View emptyState;

    private View dailyRewardCard;
    private TextView tvDailyRewardTitle;
    private TextView tvDailyRewardSub;
    private View btnClaimDaily;

    private View trendingSection;
    private View songBattleCard;
    private DeezerTrack battleA;
    private DeezerTrack battleB;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_feed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(FeedViewModel.class);
        profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);

        String uid = FirebaseManager.getInstance().getAuth().getUid();
        if (profileViewModel.getUserLiveData().getValue() == null && uid != null) {
            profileViewModel.loadUserProfile(uid);
        }

        adapter = new FeedAdapter();
        RecyclerView rvFeed = view.findViewById(R.id.rvFeed);
        if (rvFeed != null) {
            int spanCount = getResources().getInteger(R.integer.grid_span_count);
            rvFeed.setLayoutManager(new GridLayoutManager(getContext(), spanCount));
            rvFeed.setAdapter(adapter);
        }

        // 1. Daily Login Reward Card (No IAP — collect points every day!)
        dailyRewardCard = view.findViewById(R.id.dailyRewardCard);
        tvDailyRewardTitle = view.findViewById(R.id.tvDailyRewardTitle);
        tvDailyRewardSub = view.findViewById(R.id.tvDailyRewardSub);
        btnClaimDaily = view.findViewById(R.id.btnClaimDaily);
        setupDailyReward(uid);

        // 2. Live Trending Playable Strip & 3. Daily Song Battle
        trendingSection = view.findViewById(R.id.trendingSection);
        songBattleCard = view.findViewById(R.id.songBattleCard);
        RecyclerView rvTrending = view.findViewById(R.id.rvTrending);
        trendingAdapter = new TrendingTrackAdapter(track -> AudioPreviewPlayer.getInstance().toggle(track));
        if (rvTrending != null) {
            rvTrending.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
            rvTrending.setAdapter(trendingAdapter);
        }
        loadTrendingAndBattle(view, uid);

        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        if (swipeRefresh != null) {
            swipeRefresh.setOnRefreshListener(() -> {
                loadFeed();
                loadTrendingAndBattle(view, uid);
            });
        }

        shimmerContainer = view.findViewById(R.id.shimmerContainer);
        emptyState = view.findViewById(R.id.emptyState);
        TextView tvEmptyStateMessage = view.findViewById(R.id.tvEmptyStateMessage);
        if (tvEmptyStateMessage != null) tvEmptyStateMessage.setText(R.string.post_empty);

        viewModel.getPostsLiveData().observe(getViewLifecycleOwner(), posts -> {
            adapter.setPosts(posts);
            if (emptyState != null) {
                boolean isEmpty = posts == null || posts.isEmpty();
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
                if (Boolean.TRUE.equals(isLoading) && isFirstLoad && trendingAdapter.getItemCount() == 0) {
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
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getPostSuccessLiveData().observe(getViewLifecycleOwner(), success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(getContext(), R.string.post_shared, Toast.LENGTH_SHORT).show();
                loadFeed();
            }
        });

        View btnCommunityPlaylists = view.findViewById(R.id.btnCommunityPlaylists);
        if (btnCommunityPlaylists != null) {
            btnCommunityPlaylists.setOnClickListener(v -> {
                NavController navController = NavHostFragment.findNavController(this);
                androidx.navigation.NavOptions navOptions = new androidx.navigation.NavOptions.Builder()
                        .setEnterAnim(R.anim.slide_in_right)
                        .setExitAnim(R.anim.slide_out_left)
                        .setPopEnterAnim(R.anim.slide_in_left)
                        .setPopExitAnim(R.anim.slide_out_right)
                        .build();
                navController.navigate(R.id.nav_community_playlists, null, navOptions);
            });
        }

        FloatingActionButton fabAddPost = view.findViewById(R.id.fabAddPost);
        if (fabAddPost != null) {
            fabAddPost.setOnClickListener(v -> showCreatePostDialog());
        }

        AdView adViewFeed = view.findViewById(R.id.adViewFeed);
        if (adViewFeed != null) {
            adViewFeed.loadAd(new AdRequest.Builder().build());
        }

        loadFeed();
    }

    private void setupDailyReward(String uid) {
        if (dailyRewardCard == null || getContext() == null || uid == null || uid.isEmpty()) return;
        if (!PointsManager.canClaimDailyReward(getContext())) {
            dailyRewardCard.setVisibility(View.GONE);
            return;
        }
        int reward = PointsManager.peekNextDailyReward(getContext());
        int streakDay = Math.max(1, StreakManager.getStreak(getContext()));
        tvDailyRewardTitle.setText(getString(R.string.daily_reward_title_fmt, reward));
        tvDailyRewardSub.setText(getString(R.string.daily_reward_sub_fmt, streakDay));
        dailyRewardCard.setVisibility(View.VISIBLE);
        btnClaimDaily.setOnClickListener(v -> {
            btnClaimDaily.setEnabled(false);
            PointsManager.claimDailyReward(requireContext(), uid, new PointsManager.DailyRewardCallback() {
                @Override
                public void onClaimed(int rewardPoints, int day, int newTotalPoints) {
                    if (!isAdded()) return;
                    CustomToastUtil.showSuccess(requireContext(),
                            getString(R.string.daily_reward_claimed_toast, rewardPoints, newTotalPoints));
                    dailyRewardCard.setVisibility(View.GONE);
                }

                @Override
                public void onAlreadyClaimed(int day) {
                    if (isAdded()) dailyRewardCard.setVisibility(View.GONE);
                }
            });
        });
    }

    private void loadTrendingAndBattle(View root, String uid) {
        DeezerCatalogService.fetchTrending(14, tracks -> {
            if (!isAdded() || tracks == null || tracks.isEmpty()) return;
            if (trendingSection != null) trendingSection.setVisibility(View.VISIBLE);
            trendingAdapter.setTracks(tracks);

            if (tracks.size() >= 2 && songBattleCard != null) {
                int daySeed = (int) ((System.currentTimeMillis() / 86_400_000L) % (tracks.size() - 1));
                battleA = tracks.get(daySeed);
                battleB = tracks.get((daySeed + 1) % tracks.size());
                bindSongBattle(root, uid);
            }
        });
    }

    private void bindSongBattle(View root, String uid) {
        if (battleA == null || battleB == null || getContext() == null) return;
        songBattleCard.setVisibility(View.VISIBLE);

        ImageView ivA = root.findViewById(R.id.ivBattleCoverA);
        ImageView ivB = root.findViewById(R.id.ivBattleCoverB);
        TextView tvTitleA = root.findViewById(R.id.tvBattleTitleA);
        TextView tvArtistA = root.findViewById(R.id.tvBattleArtistA);
        TextView tvTitleB = root.findViewById(R.id.tvBattleTitleB);
        TextView tvArtistB = root.findViewById(R.id.tvBattleArtistB);
        TextView btnPlayA = root.findViewById(R.id.btnBattlePlayA);
        TextView btnPlayB = root.findViewById(R.id.btnBattlePlayB);
        TextView btnVoteA = root.findViewById(R.id.btnBattleVoteA);
        TextView btnVoteB = root.findViewById(R.id.btnBattleVoteB);
        TextView tvResult = root.findViewById(R.id.tvBattleResult);

        tvTitleA.setText(battleA.title);
        tvArtistA.setText(battleA.artist);
        tvTitleB.setText(battleB.title);
        tvArtistB.setText(battleB.artist);
        if (!battleA.coverUrl.isEmpty()) Glide.with(this).load(battleA.coverUrl).into(ivA);
        if (!battleB.coverUrl.isEmpty()) Glide.with(this).load(battleB.coverUrl).into(ivB);

        btnPlayA.setOnClickListener(v -> AudioPreviewPlayer.getInstance().toggle(battleA));
        btnPlayB.setOnClickListener(v -> AudioPreviewPlayer.getInstance().toggle(battleB));

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        SharedPreferences sp = requireContext().getSharedPreferences("tubespot_battle", Context.MODE_PRIVATE);
        String votedToday = sp.getString("voted_day", "");

        if (today.equals(votedToday)) {
            String winner = sp.getString("voted_winner", battleA.title);
            showBattleVotedUI(btnVoteA, btnVoteB, tvResult, winner);
            return;
        }

        View.OnClickListener voteHandler = v -> {
            DeezerTrack chosen = (v.getId() == R.id.btnBattleVoteA) ? battleA : battleB;
            sp.edit().putString("voted_day", today).putString("voted_winner", chosen.title).apply();
            showBattleVotedUI(btnVoteA, btnVoteB, tvResult, chosen.title);

            if (uid != null && !uid.isEmpty()) {
                // Award +5 points & enrich user's music taste profile automatically (no Spotify needed!)
                PointsManager.addPoints(uid, PointsManager.REWARD_SONG_BATTLE, new PointsManager.PointsCallback() {
                    @Override
                    public void onSuccess(int currentPoints) {
                        if (isAdded()) {
                            CustomToastUtil.showSuccess(requireContext(),
                                    getString(R.string.song_battle_voted_toast, PointsManager.REWARD_SONG_BATTLE));
                        }
                    }
                    @Override
                    public void onError(String message) {}
                });
                if (!chosen.artist.isEmpty()) {
                    FirebaseManager.getInstance().getDb()
                            .collection("users").document(uid)
                            .update("topArtists", FieldValue.arrayUnion(chosen.artist));
                }
            }
        };
        btnVoteA.setOnClickListener(voteHandler);
        btnVoteB.setOnClickListener(voteHandler);
    }

    private void showBattleVotedUI(TextView btnVoteA, TextView btnVoteB, TextView tvResult, String winnerTitle) {
        btnVoteA.setEnabled(false);
        btnVoteB.setEnabled(false);
        btnVoteA.setAlpha(0.55f);
        btnVoteB.setAlpha(0.55f);
        tvResult.setText(getString(R.string.song_battle_voted_result, winnerTitle));
        tvResult.setVisibility(View.VISIBLE);
    }

    private void loadFeed() {
        String countryCode = CountryUtil.getCountryCode(requireContext());
        if (countryCode == null || countryCode.isEmpty()) countryCode = "TR";
        viewModel.loadPosts(countryCode);
    }

    private void showCreatePostDialog() {
        if (getContext() == null) return;
        User currentUser = profileViewModel.getUserLiveData().getValue();
        if (currentUser == null) {
            Toast.makeText(getContext(), R.string.user_loading, Toast.LENGTH_SHORT).show();
            return;
        }

        float dp = getResources().getDisplayMetrics().density;
        int pad = (int) (18 * dp);
        LinearLayout box = new LinearLayout(getContext());
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad, pad, 0);

        final EditText input = new EditText(getContext());
        input.setHint(R.string.post_hint);
        input.setLines(3);
        box.addView(input);

        // Optional Deezer track search to attach a playable 30s song card!
        LinearLayout searchRow = new LinearLayout(getContext());
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setPadding(0, (int) (10 * dp), 0, 0);

        final EditText etTrackQuery = new EditText(getContext());
        etTrackQuery.setHint(R.string.post_attach_song_hint);
        etTrackQuery.setSingleLine(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        searchRow.addView(etTrackQuery, lp);

        final TextView btnFindTrack = new TextView(getContext());
        btnFindTrack.setText(R.string.btn_find_song);
        btnFindTrack.setTextColor(requireContext().getColor(R.color.colorPrimary));
        btnFindTrack.setPadding((int) (12 * dp), (int) (8 * dp), (int) (4 * dp), (int) (8 * dp));
        btnFindTrack.setTextSize(13f);
        searchRow.addView(btnFindTrack);
        box.addView(searchRow);

        final TextView tvPickedTrack = new TextView(getContext());
        tvPickedTrack.setTextColor(requireContext().getColor(R.color.colorPrimary));
        tvPickedTrack.setTextSize(12f);
        tvPickedTrack.setPadding(0, (int) (6 * dp), 0, 0);
        tvPickedTrack.setVisibility(View.GONE);
        box.addView(tvPickedTrack);

        final DeezerTrack[] picked = {null};
        btnFindTrack.setOnClickListener(v -> {
            String q = etTrackQuery.getText().toString().trim();
            if (q.isEmpty()) return;
            btnFindTrack.setEnabled(false);
            DeezerCatalogService.searchTracks(q, 5, results -> {
                btnFindTrack.setEnabled(true);
                if (!isAdded() || results == null || results.isEmpty()) {
                    if (isAdded()) Toast.makeText(getContext(), R.string.song_search_no_results, Toast.LENGTH_SHORT).show();
                    return;
                }
                String[] labels = new String[results.size()];
                for (int i = 0; i < results.size(); i++) labels[i] = results.get(i).displayLabel();
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.pick_song_title)
                        .setItems(labels, (d, idx) -> {
                            picked[0] = results.get(idx);
                            tvPickedTrack.setText("🎵 " + picked[0].displayLabel());
                            tvPickedTrack.setVisibility(View.VISIBLE);
                            AudioPreviewPlayer.getInstance().play(picked[0]);
                        })
                        .show();
            });
        });

        new AlertDialog.Builder(getContext())
                .setTitle(R.string.post_title)
                .setView(box)
                .setPositiveButton(R.string.post_share, (dialog, which) -> {
                    String content = input.getText().toString().trim();
                    if (content.isEmpty() && picked[0] != null) {
                        content = "🎧 " + picked[0].displayLabel();
                    }
                    if (content.isEmpty()) return;

                    ProfanityFilterUtil.ValidationResult validationResult = ProfanityFilterUtil.validateContent(content);
                    if (!validationResult.isValid()) {
                        MotionUtils.shakeError(input);
                        CustomToastUtil.showWarning(getContext(), validationResult.getLocalizedErrorMessage(getContext()));
                        return;
                    }

                    String countryCode = CountryUtil.getCountryCode(requireContext());
                    if (countryCode == null || countryCode.isEmpty()) countryCode = "TR";

                    Post post = new Post(
                            currentUser.getId(),
                            currentUser.getName(),
                            currentUser.getPhotoUrl(),
                            content,
                            countryCode,
                            currentUser.isAdmin()
                    );
                    if (picked[0] != null) {
                        post.setTrackTitle(picked[0].title);
                        post.setTrackArtist(picked[0].artist);
                        post.setTrackCoverUrl(picked[0].coverUrl);
                        post.setTrackPreviewUrl(picked[0].previewUrl);
                    }
                    viewModel.createPost(post);
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}
