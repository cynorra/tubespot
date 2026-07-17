package com.cynorra.tubespot.presentation.collab;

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

public class CollabFragment extends Fragment {
    private CollabViewModel viewModel;
    private CollabAdapter adapter;
    private RecyclerView rvCollab;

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
        if(rvCollab != null) {
            int spanCount = getResources().getInteger(R.integer.grid_span_count);
            rvCollab.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(getContext(), spanCount));
            rvCollab.setAdapter(adapter);
        }

        viewModel.getCollabsLiveData().observe(getViewLifecycleOwner(), collabs -> {
            adapter.setCollabs(collabs);
        });

        viewModel.loadCollabs();
    }
}
