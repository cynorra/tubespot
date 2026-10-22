package com.cynorra.tubespot.presentation.feed;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.domain.model.Post;
import com.cynorra.tubespot.presentation.profile.ProfileViewModel;
import com.cynorra.tubespot.util.CustomToastUtil;
import com.cynorra.tubespot.util.MotionUtils;
import com.cynorra.tubespot.util.ProfanityFilterUtil;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.Locale;

public class FeedFragment extends Fragment {
    private FeedViewModel viewModel;
    private ProfileViewModel profileViewModel; // to get current user details
    private FeedAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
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
        profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        
        // Ensure profile is loaded for current user
        if (profileViewModel.getUserLiveData().getValue() == null) {
            String uid = FirebaseManager.getInstance().getAuth().getUid();
            if (uid != null) {
                profileViewModel.loadUserProfile(uid);
            }
        }

        adapter = new FeedAdapter();

        RecyclerView rvFeed = view.findViewById(R.id.rvFeed);
        if (rvFeed != null) {
            int spanCount = getResources().getInteger(R.integer.grid_span_count);
            rvFeed.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(getContext(), spanCount));
            rvFeed.setAdapter(adapter);
        }

        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        if (swipeRefresh != null) {
            swipeRefresh.setOnRefreshListener(this::loadFeed);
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
            AdRequest adRequest = new AdRequest.Builder().build();
            adViewFeed.loadAd(adRequest);
        }

        loadFeed();
    }
    
    private void loadFeed() {
        String countryCode = com.cynorra.tubespot.util.CountryUtil.getCountryCode(requireContext());
        if (countryCode == null || countryCode.isEmpty()) countryCode = "TR";
        viewModel.loadPosts(countryCode);
    }
    
    private void showCreatePostDialog() {
        if (getContext() == null) return;
        com.cynorra.tubespot.domain.model.User currentUser = profileViewModel.getUserLiveData().getValue();
        if (currentUser == null) {
            Toast.makeText(getContext(), R.string.user_loading, Toast.LENGTH_SHORT).show();
            return;
        }

        final EditText input = new EditText(getContext());
        input.setHint(R.string.post_hint);
        input.setLines(3);

        new AlertDialog.Builder(getContext())
            .setTitle(R.string.post_title)
            .setView(input)
            .setPositiveButton(R.string.post_share, (dialog, which) -> {
                String content = input.getText().toString().trim();
                if (content.isEmpty()) return;
                
                ProfanityFilterUtil.ValidationResult validationResult = ProfanityFilterUtil.validateContent(content);
                if (!validationResult.isValid()) {
                    MotionUtils.shakeError(input);
                    CustomToastUtil.showWarning(getContext(), validationResult.getLocalizedErrorMessage(getContext()));
                    return;
                }
                
                String countryCode = com.cynorra.tubespot.util.CountryUtil.getCountryCode(requireContext());
                if (countryCode == null || countryCode.isEmpty()) countryCode = "TR";
                
                Post post = new Post(
                    currentUser.getId(),
                    currentUser.getName(),
                    currentUser.getPhotoUrl(),
                    content,
                    countryCode,
                    currentUser.isAdmin()
                );
                
                viewModel.createPost(post);
            })
            .setNegativeButton(R.string.btn_cancel, null)
            .show();
    }
}
