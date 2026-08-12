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

import android.widget.EditText;
import android.widget.ImageView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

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
import com.cynorra.tubespot.domain.model.User;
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
        ImageView ivInstagram = view.findViewById(R.id.ivInstagram);
        Button btnEditInstagram = view.findViewById(R.id.btnEditInstagram);
        ImageView ivTikTok = view.findViewById(R.id.ivTikTok);
        Button btnEditTikTok = view.findViewById(R.id.btnEditTikTok);
        TextView btnThemeSetting = view.findViewById(R.id.btnThemeSetting);
        TextView btnLanguageSetting = view.findViewById(R.id.btnLanguageSetting);
        View btnShareInstagramStory = view.findViewById(R.id.btnShareInstagramStory);

        if (btnShareInstagramStory != null) {
            MotionUtils.attachPressScale(btnShareInstagramStory);
            btnShareInstagramStory.setOnClickListener(v -> {
                User currentUser = viewModel.getUserLiveData().getValue();
                if (currentUser != null) {
                    com.cynorra.tubespot.util.InstagramStoryShareUtil.shareUserCardToInstagramStory(getContext(), currentUser);
                } else {
                    Toast.makeText(getContext(), "Profil bilgileri yükleniyor...", Toast.LENGTH_SHORT).show();
                }
            });
        }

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

            if (user.getInstagramHandle() != null && !user.getInstagramHandle().isEmpty()) {
                ivInstagram.setVisibility(View.VISIBLE);
                btnEditInstagram.setText("IG: @" + user.getInstagramHandle());
                
                View.OnClickListener igClickListener = v -> {
                    String url = "https://instagram.com/" + user.getInstagramHandle();
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    if (getContext() != null) {
                        getContext().startActivity(intent);
                    }
                };
                ivInstagram.setOnClickListener(igClickListener);
            } else {
                ivInstagram.setVisibility(View.GONE);
                btnEditInstagram.setText("Instagram Ekle");
                ivInstagram.setOnClickListener(null);
            }

            btnEditInstagram.setOnClickListener(v -> {
                if (getContext() != null) {
                    final EditText input = new EditText(getContext());
                    input.setHint("Kullanıcı adı (ör: cynorra)");
                    input.setText(user.getInstagramHandle());
                    
                    new AlertDialog.Builder(getContext())
                        .setTitle("Instagram Kullanıcı Adı")
                        .setView(input)
                        .setPositiveButton("Kaydet", (dialog, which) -> {
                            String handle = input.getText().toString().trim();
                            if (handle.startsWith("@")) handle = handle.substring(1);
                            viewModel.updateInstagramHandle(user.getId(), handle);
                        })
                        .setNegativeButton("İptal", null)
                        .show();
                }
            });

            if (user.getTiktokHandle() != null && !user.getTiktokHandle().isEmpty()) {
                ivTikTok.setVisibility(View.VISIBLE);
                btnEditTikTok.setText("TikTok: @" + user.getTiktokHandle());
                
                View.OnClickListener tiktokClickListener = v -> {
                    String url = "https://tiktok.com/@" + user.getTiktokHandle();
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    if (getContext() != null) {
                        getContext().startActivity(intent);
                    }
                };
                ivTikTok.setOnClickListener(tiktokClickListener);
            } else {
                ivTikTok.setVisibility(View.GONE);
                btnEditTikTok.setText(getString(R.string.btn_tiktok));
                ivTikTok.setOnClickListener(null);
            }

            btnEditTikTok.setOnClickListener(v -> {
                if (getContext() != null) {
                    final EditText input = new EditText(getContext());
                    input.setHint("Kullanıcı adı (ör: cynorra)");
                    input.setText(user.getTiktokHandle());
                    
                    new AlertDialog.Builder(getContext())
                        .setTitle("TikTok Kullanıcı Adı")
                        .setView(input)
                        .setPositiveButton("Kaydet", (dialog, which) -> {
                            String handle = input.getText().toString().trim();
                            if (handle.startsWith("@")) handle = handle.substring(1);
                            viewModel.updateTiktokHandle(user.getId(), handle);
                        })
                        .setNegativeButton("İptal", null)
                        .show();
                }
            });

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

        btnThemeSetting.setOnClickListener(v -> showThemePicker());
        btnLanguageSetting.setOnClickListener(v -> showLanguagePicker());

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

    private void showThemePicker() {
        if (getContext() == null) return;
        String[] options = {getString(R.string.theme_light), getString(R.string.theme_dark), getString(R.string.theme_system)};
        new AlertDialog.Builder(getContext())
            .setTitle(getString(R.string.settings_theme))
            .setItems(options, (dialog, which) -> {
                if (which == 0) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                } else if (which == 1) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                }
            })
            .show();
    }

    private void showLanguagePicker() {
        if (getContext() == null) return;
        String[] options = {"English 🇬🇧", "Türkçe 🇹🇷", "Deutsch 🇩🇪", "Español 🇪🇸", "Français 🇫🇷", "Русский 🇷🇺"};
        String[] tags = {"en", "tr", "de", "es", "fr", "ru"};
        new AlertDialog.Builder(getContext())
            .setTitle(getString(R.string.settings_language))
            .setItems(options, (dialog, which) -> {
                if (which >= 0 && which < tags.length) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tags[which]));
                }
            })
            .show();
    }
}
