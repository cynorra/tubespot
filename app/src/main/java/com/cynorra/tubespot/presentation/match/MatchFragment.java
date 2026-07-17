package com.cynorra.tubespot.presentation.match;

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
import android.widget.Toast;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.AdError;
import com.cynorra.tubespot.R;

public class MatchFragment extends Fragment {
    private MatchViewModel viewModel;
    private MatchAdapter adapter;
    private RecyclerView rvMatch;
    private InterstitialAd mInterstitialAd;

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
                mInterstitialAd.show(requireActivity());
            } else {
                Toast.makeText(getContext(), "Bağlantı kuruluyor: " + match.getOtherUser().getName(), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.loadMatches();
        loadInterstitialAd();
    }

    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(requireContext(),"ca-app-pub-4674211063760769/9294505851", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        mInterstitialAd = interstitialAd;
                        mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                // Ad closed, proceed and reload
                                mInterstitialAd = null;
                                Toast.makeText(getContext(), "Bağlantı ekranına gidiliyor...", Toast.LENGTH_SHORT).show();
                                loadInterstitialAd();
                            }
                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {
                                mInterstitialAd = null;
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
