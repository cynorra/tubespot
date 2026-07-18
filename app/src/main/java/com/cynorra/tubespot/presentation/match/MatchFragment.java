package com.cynorra.tubespot.presentation.match;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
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

public class MatchFragment extends Fragment {
    private MatchViewModel viewModel;
    private MatchAdapter adapter;
    private RecyclerView rvMatch;
    private InterstitialAd mInterstitialAd;
    private Match pendingMatch;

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
        if(rvMatch != null) {
            rvMatch.setLayoutManager(new LinearLayoutManager(getContext()));
            rvMatch.setAdapter(adapter);
        }

        viewModel.getMatchesLiveData().observe(getViewLifecycleOwner(), matches -> {
            adapter.setMatches(matches);
        });

        viewModel.getErrorLiveData().observe(getViewLifecycleOwner(), message -> {
            if (getContext() != null) {
                Toast.makeText(getContext(), getString(R.string.match_load_error), Toast.LENGTH_SHORT).show();
            }
        });

        adapter.setOnMatchClickListener(match -> {
            if (mInterstitialAd != null) {
                pendingMatch = match;
                mInterstitialAd.show(requireActivity());
            } else {
                openChat(match);
            }
        });

        viewModel.loadMatches();
        loadInterstitialAd();
    }

    private void openChat(Match match) {
        if (match.getOtherUser() == null || getContext() == null) {
            return;
        }
        Bundle args = new Bundle();
        args.putString(ChatFragment.ARG_OTHER_USER_ID, match.getOtherUser().getId());
        args.putString(ChatFragment.ARG_OTHER_USER_NAME, match.getOtherUser().getName());
        args.putString(ChatFragment.ARG_OTHER_USER_PHOTO_URL, match.getOtherUser().getPhotoUrl());
        NavHostFragment.findNavController(this).navigate(R.id.nav_chat, args);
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
