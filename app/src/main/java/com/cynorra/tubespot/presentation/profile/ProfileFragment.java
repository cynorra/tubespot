package com.cynorra.tubespot.presentation.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.google.firebase.auth.FirebaseAuth;

public class ProfileFragment extends Fragment {
    private ProfileViewModel viewModel;
    private ImageView ivProfileAvatar;
    private TextView tvProfileName;
    private TextView tvProfileInstrument;
    private Button btnEditProfile;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        
        ivProfileAvatar = view.findViewById(R.id.ivProfileAvatar);
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileInstrument = view.findViewById(R.id.tvProfileInstrument);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);

        viewModel.getUserLiveData().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                tvProfileName.setText(user.getDisplayName() != null ? user.getDisplayName() : "No Name");
                tvProfileInstrument.setText("Instrument: " + (user.getInstrument() != null ? user.getInstrument() : "None"));
                
                if (user.getPhotoUrl() != null && !user.getPhotoUrl().isEmpty()) {
                    Glide.with(this).load(user.getPhotoUrl()).circleCrop().into(ivProfileAvatar);
                }
            }
        });

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            viewModel.loadUserProfile(FirebaseAuth.getInstance().getCurrentUser().getUid());
        }
    }
}
