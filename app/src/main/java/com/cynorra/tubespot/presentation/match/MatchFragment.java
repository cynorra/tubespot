package com.cynorra.tubespot.presentation.match;

import static nl.dionsegijn.konfetti.core.Position.Relative;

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
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.AdError;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.Match;
import com.cynorra.tubespot.presentation.chat.ChatFragment;
import com.cynorra.tubespot.util.MotionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import nl.dionsegijn.konfetti.core.PartyFactory;
import nl.dionsegijn.konfetti.core.emitter.Emitter;
import nl.dionsegijn.konfetti.core.emitter.EmitterConfig;
import nl.dionsegijn.konfetti.core.models.Shape;
import nl.dionsegijn.konfetti.xml.KonfettiView;

public class MatchFragment extends Fragment implements MatchDetailBottomSheetFragment.OnStartChatListener {
    private MatchViewModel viewModel;
    private MatchAdapter adapter;
    private RecyclerView rvMatch;
    private InterstitialAd mInterstitialAd;
    private Match pendingMatch;
    private View emptyState;
    private KonfettiView konfettiView;
    private boolean sameSongCelebrated = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_match, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(MatchViewModel.class);
        adapter = new MatchAdapter();

        rvMatch = view.findViewById(R.id.rvMatches);
        if (rvMatch != null) {
            int spanCount = getResources().getInteger(R.integer.grid_span_count);
            androidx.recyclerview.widget.GridLayoutManager glm = new androidx.recyclerview.widget.GridLayoutManager(getContext(), spanCount);
            glm.setSpanSizeLookup(new androidx.recyclerview.widget.GridLayoutManager.SpanSizeLookup() {
                @Override
                public int getSpanSize(int position) {
                    return adapter.getItemViewType(position) == MatchAdapter.VIEW_TYPE_HEADER ? spanCount : 1;
                }
            });
            rvMatch.setLayoutManager(glm);
            rvMatch.setAdapter(adapter);
        }

        konfettiView = view.findViewById(R.id.konfettiView);

        emptyState = view.findViewById(R.id.emptyState);
        TextView tvEmptyStateMessage = view.findViewById(R.id.tvEmptyStateMessage);
        if (tvEmptyStateMessage != null) {
            tvEmptyStateMessage.setText(R.string.empty_match_message);
        }
        ImageView ivEmptyStateIcon = view.findViewById(R.id.ivEmptyStateIcon);
        if (ivEmptyStateIcon != null) {
            ivEmptyStateIcon.setImageResource(R.drawable.ic_nav_match);
        }

        viewModel.getMatchesLiveData().observe(getViewLifecycleOwner(), matches -> {
            adapter.setMatches(matches);
            if (emptyState != null) {
                boolean isEmpty = matches == null || matches.isEmpty();
                if (isEmpty && emptyState.getVisibility() != View.VISIBLE) {
                    emptyState.setVisibility(View.VISIBLE);
                    MotionUtils.revealIn(emptyState);
                } else if (!isEmpty) {
                    emptyState.setVisibility(View.GONE);
                }
            }
            if (!sameSongCelebrated && hasSameSongMatch(matches)) {
                sameSongCelebrated = true;
                celebrateSameSongMatch();
            }
        });

        viewModel.getErrorLiveData().observe(getViewLifecycleOwner(), message -> {
            if (getContext() != null) {
                Toast.makeText(getContext(), getString(R.string.match_load_error), Toast.LENGTH_SHORT).show();
            }
        });

        adapter.setOnMatchClickListener(match -> {
            MatchDetailBottomSheetFragment bottomSheet = MatchDetailBottomSheetFragment.newInstance(match);
            bottomSheet.setOnStartChatListener(m -> {
                if (mInterstitialAd != null) {
                    pendingMatch = m;
                    mInterstitialAd.show(requireActivity());
                } else {
                    openChat(m);
                }
            });
            bottomSheet.show(getChildFragmentManager(), "MatchDetailBottomSheet");
        });

        viewModel.loadMatches();
        loadInterstitialAd();
    }

    @Override
    public void onStartChat(Match match) {
        if (mInterstitialAd != null && getActivity() != null) {
            pendingMatch = match;
            mInterstitialAd.show(requireActivity());
        } else {
            openChat(match);
        }
    }

    private boolean hasSameSongMatch(List<MatchListItem> matches) {
        if (matches == null) {
            return false;
        }
        String sameSongHeader = getString(R.string.match_section_same_song);
        for (MatchListItem item : matches) {
            if (item.getType() == MatchListItem.Type.HEADER && sameSongHeader.equals(item.getHeaderTitle())) {
                return true;
            }
        }
        return false;
    }

    /** One-shot confetti burst to celebrate finding someone listening to the exact same track right now. */
    private void celebrateSameSongMatch() {
        if (konfettiView == null) {
            return;
        }
        List<Integer> brandColors = Arrays.asList(0x1DB954, 0x1AA34A, 0xFFFFFF, 0xB3B3B3);
        EmitterConfig emitterConfig = new Emitter(150L, TimeUnit.MILLISECONDS).max(120);
        konfettiView.start(
                new PartyFactory(emitterConfig)
                        .spread(360)
                        .shapes(Arrays.asList(Shape.Square.INSTANCE, Shape.Circle.INSTANCE))
                        .colors(brandColors)
                        .setSpeedBetween(0f, 30f)
                        .position(new Relative(0.5, 0.25))
                        .build());
    }

    private void openChat(Match match) {
        if (match.getOtherUser() == null || getContext() == null) {
            return;
        }
        Bundle args = new Bundle();
        args.putString(ChatFragment.ARG_OTHER_USER_ID, match.getOtherUser().getId());
        args.putString(ChatFragment.ARG_OTHER_USER_NAME, match.getOtherUser().getName());
        args.putString(ChatFragment.ARG_OTHER_USER_PHOTO_URL, match.getOtherUser().getPhotoUrl());
        NavOptions navOptions = new NavOptions.Builder()
                .setEnterAnim(R.anim.fade_in_slide_up)
                .setExitAnim(android.R.anim.fade_out)
                .setPopEnterAnim(android.R.anim.fade_in)
                .setPopExitAnim(R.anim.fade_out_slide_down)
                .build();
        NavHostFragment.findNavController(this).navigate(R.id.nav_chat, args, navOptions);
    }

    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(requireContext(), getString(R.string.admob_interstitial_match_unit_id), adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        mInterstitialAd = interstitialAd;
                        mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                mInterstitialAd = null;
                                if (pendingMatch != null) {
                                    openChat(pendingMatch);
                                    pendingMatch = null;
                                }
                                loadInterstitialAd();
                            }
                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {
                                mInterstitialAd = null;
                                if (pendingMatch != null) {
                                    openChat(pendingMatch);
                                    pendingMatch = null;
                                }
                            }
                        });
                    }
                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        mInterstitialAd = null;
                    }
                });
    }
}
