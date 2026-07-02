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
import com.cynorra.tubespot.R;

public class MatchFragment extends Fragment {
    private MatchViewModel viewModel;
    private MatchAdapter adapter;
    private RecyclerView rvMatch;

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

        viewModel.loadMatches();
    }
}
