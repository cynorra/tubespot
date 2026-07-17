package com.cynorra.tubespot.presentation.concert;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import com.cynorra.tubespot.R;

public class ConcertFragment extends Fragment {
    private ConcertViewModel viewModel;
    private ConcertAdapter adapter;
    private RecyclerView rvConcerts;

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
        if(rvConcerts != null) {
            int spanCount = getResources().getInteger(R.integer.grid_span_count);
            rvConcerts.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(getContext(), spanCount));
            rvConcerts.setAdapter(adapter);
        }

        viewModel.getConcertsLiveData().observe(getViewLifecycleOwner(), concerts -> {
            adapter.setConcerts(concerts);
        });

        viewModel.loadConcerts();
    }
}
