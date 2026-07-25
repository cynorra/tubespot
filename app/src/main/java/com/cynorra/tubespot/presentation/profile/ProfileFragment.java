package com.cynorra.tubespot.presentation.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cynorra.tubespot.AuthActivity;
import com.cynorra.tubespot.PrivacyPolicyActivity;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.data.local.TokenStore;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.util.MotionUtils;
import com.cynorra.tubespot.util.RoleUtils;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseUser;

public class ProfileFragment extends Fragment {

    private ProfileViewModel viewModel;
    private final TopArtistsAdapter topArtistsAdapter = new TopArtistsAdapter();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        ShapeableImageView ivProfilePicture = view.findViewById(R.id.ivProfilePicture);
        TextView tvProfileName = view.findViewById(R.id.tvProfileName);
        TextView tvRoleTitle = view.findViewById(R.id.tvRoleTitle);
        LinearLayout llCurrentlyPlaying = view.findViewById(R.id.llCurrentlyPlaying);
        TextView tvCurrentlyPlaying = view.findViewById(R.id.tvCurrentlyPlaying);
        RecyclerView rvTopArtists = view.findViewById(R.id.rvTopArtists);
        Button btnLogout = view.findViewById(R.id.btnLogout);
        Button btnPrivacyPolicy = view.findViewById(R.id.btnPrivacyPolicy);

        rvTopArtists.setLayoutManager(new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false));
        rvTopArtists.setAdapter(topArtistsAdapter);

        viewModel.getUserLiveData().observe(getViewLifecycleOwner(), user -> {
            if (user == null) {
                return;
            }
            tvProfileName.setText(user.getName() != null ? user.getName() : getString(R.string.default_user_name));
            String role = RoleUtils.getLocalizedRole(requireContext(), user.getRole());
            String instrument = RoleUtils.getLocalizedInstrument(requireContext(), user.getInstrument());
            tvRoleTitle.setText(role + " • " + instrument);
            topArtistsAdapter.setArtists(user.getTopArtists());

            if (user.getPhotoUrl() != null && !user.getPhotoUrl().isEmpty()) {
                Glide.with(this).load(user.getPhotoUrl())
                        .placeholder(R.drawable.ic_avatar_placeholder)
                        .into(ivProfilePicture);
            }

            if (user.getCurrentlyPlaying() != null && !user.getCurrentlyPlaying().isEmpty()) {
                llCurrentlyPlaying.setVisibility(View.VISIBLE);
                tvCurrentlyPlaying.setText(user.getCurrentlyPlaying());
                MotionUtils.startPulse(llCurrentlyPlaying);

                if (user.getCurrentlyPlayingUrl() != null && !user.getCurrentlyPlayingUrl().isEmpty()) {
                    MotionUtils.attachPressScale(llCurrentlyPlaying);
                    llCurrentlyPlaying.setOnClickListener(v -> {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(user.getCurrentlyPlayingUrl()));
                        if (getContext() != null) {
                            getContext().startActivity(intent);
                        }
                    });
                } else {
                    llCurrentlyPlaying.setOnClickListener(null);
                }
            } else {
                MotionUtils.stopPulse(llCurrentlyPlaying);
                llCurrentlyPlaying.setVisibility(View.GONE);
            }
        });

        viewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            if (error != null && getContext() != null) {
                Toast.makeText(getContext(), getString(R.string.profile_load_error), Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(v -> logout());
        btnPrivacyPolicy.setOnClickListener(v -> {
            if (getContext() != null) {
                startActivity(new Intent(getContext(), PrivacyPolicyActivity.class));
            }
        });

        FirebaseUser currentUser = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (currentUser == null) {
            tvProfileName.setText(getString(R.string.default_user_name));
            return;
        }
        viewModel.loadUserProfile(currentUser.getUid());
    }

    private void logout() {
        FirebaseManager.getInstance().getAuth().signOut();
        if (getContext() != null) {
            TokenStore.getInstance(getContext()).clear();
        }
        Intent intent = new Intent(getActivity(), AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}
