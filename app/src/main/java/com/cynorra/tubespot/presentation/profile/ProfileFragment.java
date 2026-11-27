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
import com.cynorra.tubespot.MusicTasteActivity;
import com.cynorra.tubespot.PrivacyPolicyActivity;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.User;
import com.cynorra.tubespot.data.local.TokenStore;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.remote.SpotifyConfig;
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
        TextView tvProfilePoints = view.findViewById(R.id.tvProfilePoints);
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
                    Toast.makeText(getContext(), getString(R.string.profile_loading), Toast.LENGTH_SHORT).show();
                }
            });
        }

        setupGrowthCard(view);

        setupGrowthCard(view);

        Button btnLinkGoogle = view.findViewById(R.id.btnLinkGoogle);
        FirebaseUser signedIn = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (signedIn != null && signedIn.isAnonymous() && !SpotifyConfig.ENABLED) {
            btnLinkGoogle.setVisibility(View.VISIBLE);
            btnLinkGoogle.setOnClickListener(v -> startActivity(
                    new Intent(requireContext(), AuthActivity.class)
                            .putExtra(AuthActivity.EXTRA_LINK_ONLY, true)));
        }

        TextView lblTopArtists =view.findViewById(R.id.lblTopArtists);
        lblTopArtists.setText(getString(R.string.lbl_top_artists) + " ✎");
        lblTopArtists.setOnClickListener(v -> startActivity(
                new Intent(requireContext(), MusicTasteActivity.class)
                        .putExtra(MusicTasteActivity.EXTRA_FROM_PROFILE, true)));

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
            if (tvProfilePoints != null) {
                tvProfilePoints.setText(getString(R.string.points_badge_format, user.getPoints()));
            }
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
                btnEditInstagram.setText(getString(R.string.btn_instagram));
                ivInstagram.setOnClickListener(null);
            }

            btnEditInstagram.setOnClickListener(v -> {
                if (getContext() != null) {
                    final EditText input = new EditText(getContext());
                    input.setHint(R.string.handle_hint);
                    input.setText(user.getInstagramHandle());
                    
                    new AlertDialog.Builder(getContext())
                        .setTitle(R.string.instagram_dialog_title)
                        .setView(input)
                        .setPositiveButton(R.string.btn_save, (dialog, which) -> {
                            String handle = input.getText().toString().trim();
                            if (handle.startsWith("@")) handle = handle.substring(1);
                            viewModel.updateInstagramHandle(user.getId(), handle);
                        })
                        .setNegativeButton(R.string.btn_cancel, null)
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
                    input.setHint(R.string.handle_hint);
                    input.setText(user.getTiktokHandle());
                    
                    new AlertDialog.Builder(getContext())
                        .setTitle(R.string.tiktok_dialog_title)
                        .setView(input)
                        .setPositiveButton(R.string.btn_save, (dialog, which) -> {
                            String handle = input.getText().toString().trim();
                            if (handle.startsWith("@")) handle = handle.substring(1);
                            viewModel.updateTiktokHandle(user.getId(), handle);
                        })
                        .setNegativeButton(R.string.btn_cancel, null)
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
        Button btnDeleteAccount = view.findViewById(R.id.btnDeleteAccount);
        btnDeleteAccount.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_account_title)
                .setMessage(R.string.delete_account_message)
                .setPositiveButton(R.string.delete_account_confirm, (dialog, which) -> deleteAccount())
                .setNegativeButton(R.string.btn_cancel, null)
                .show());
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

    @Override
    public void onResume() {
        super.onResume();
        // Picks up changes made in the music taste editor.
        FirebaseUser user = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (user != null && viewModel != null && viewModel.getUserLiveData().getValue() != null) {
            viewModel.loadUserProfile(user.getUid());
        }
    }

    private void logout() {
        FirebaseUser user = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (user == null || !user.isAnonymous()) {
            finishLogout();
            return;
        }
        // A guest account is abandoned on sign-out, so remove its profile instead of leaving a
        // ghost user behind in other people's match and collab lists. Sign out only once the
        // delete has settled (the rules need the signed-in user), but never hang on a slow network.
        final java.util.concurrent.atomic.AtomicBoolean done = new java.util.concurrent.atomic.AtomicBoolean(false);
        Runnable finish = () -> {
            if (done.compareAndSet(false, true)) {
                finishLogout();
            }
        };
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(finish, 3000L);
        FirebaseManager.getInstance().getDb().collection("users").document(user.getUid())
                .delete()
                .addOnCompleteListener(task -> finish.run());
    }

    /**
     * In-app account deletion (Google Play requirement): removes the user's posts and profile
     * document, then the sign-in itself. If the sign-in is too old to delete, the data is already
     * gone, so the user is signed out and told to repeat the step after signing in again.
     */
    private void deleteAccount() {
        FirebaseUser user = FirebaseManager.getInstance().getAuth().getCurrentUser();
        if (user == null || getContext() == null) {
            return;
        }
        final android.content.Context appContext = requireContext().getApplicationContext();
        final String uid = user.getUid();
        com.google.firebase.firestore.FirebaseFirestore db = FirebaseManager.getInstance().getDb();

        db.collection("posts").whereEqualTo("authorId", uid).limit(100).get()
                .addOnCompleteListener(postsTask -> {
                    com.google.firebase.firestore.WriteBatch batch = db.batch();
                    if (postsTask.isSuccessful() && postsTask.getResult() != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot post : postsTask.getResult()) {
                            batch.delete(post.getReference());
                        }
                    }
                    batch.delete(db.collection("users").document(uid));
                    batch.commit().addOnCompleteListener(commitTask -> {
                        if (!commitTask.isSuccessful()) {
                            Toast.makeText(appContext, R.string.delete_account_failed, Toast.LENGTH_LONG).show();
                            return;
                        }
                        user.delete().addOnCompleteListener(deleteTask -> {
                            if (!deleteTask.isSuccessful()) {
                                Toast.makeText(appContext, R.string.delete_account_relogin, Toast.LENGTH_LONG).show();
                            }
                            com.cynorra.tubespot.data.local.GuestSession.clear(appContext);
                            finishLogout();
                        });
                    });
                });
    }

    private void clearGoogleCredentialState() {
        if (getContext() == null) {
            return;
        }
        androidx.credentials.CredentialManager.create(requireContext()).clearCredentialStateAsync(
                new androidx.credentials.ClearCredentialStateRequest(),
                null,
                androidx.core.content.ContextCompat.getMainExecutor(requireContext()),
                new androidx.credentials.CredentialManagerCallback<Void, androidx.credentials.exceptions.ClearCredentialException>() {
                    @Override
                    public void onResult(Void result) {
                    }

                    @Override
                    public void onError(androidx.credentials.exceptions.ClearCredentialException e) {
                    }
                });
    }

    private void finishLogout() {
        FirebaseManager.getInstance().getAuth().signOut();
        clearGoogleCredentialState();
        if (getContext() != null) {
            TokenStore.getInstance(getContext()).clear();
        }
        if (getActivity() == null) {
            return;
        }
        Intent intent = new Intent(getActivity(), AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        getActivity().finish();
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
        String[] options = {"English", "Türkçe", "Español", "Русский", "中文", "日本語", "한국어", "हिन्दी", "العربية"};
        String[] tags = {"en", "tr", "es", "ru", "zh", "ja", "ko", "hi", "ar"};
        new AlertDialog.Builder(getContext())
            .setTitle(getString(R.string.settings_language))
            .setItems(options, (dialog, which) -> {
                if (which >= 0 && which < tags.length) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tags[which]));
                }
            })
            .show();
    }

    /** Streak, weekly wrapped card, invite link and "what are you listening to" status. */
    private void setupGrowthCard(View view) {
        android.content.Context ctx = requireContext();
        TextView tvStreak = view.findViewById(R.id.tvStreak);
        TextView tvBest = view.findViewById(R.id.tvStreakBest);
        TextView tvBadges = view.findViewById(R.id.tvBadges);
        final int streak = com.cynorra.tubespot.util.StreakManager.getStreak(ctx);
        tvStreak.setText("🔥 " + getString(R.string.growth_streak_fmt, streak));
        tvBest.setText(getString(R.string.growth_best_fmt,
                com.cynorra.tubespot.util.StreakManager.getLongest(ctx),
                com.cynorra.tubespot.util.StreakManager.getTotalDays(ctx)));
        java.util.List<Integer> badges = com.cynorra.tubespot.util.StreakManager.earnedBadges(ctx);
        if (badges.isEmpty()) {
            tvBadges.setText(R.string.growth_badges_none);
        } else {
            StringBuilder sb = new StringBuilder();
            for (int b : badges) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(getString(R.string.badge_day_fmt, b));
            }
            tvBadges.setText(getString(R.string.growth_badge_fmt, sb.toString()));
        }

        final FirebaseUser me = FirebaseManager.getInstance().getAuth().getCurrentUser();
        final String uid = me != null ? me.getUid() : "";

        view.findViewById(R.id.btnShareWrapped).setOnClickListener(v -> {
            int days = com.cynorra.tubespot.util.StreakManager.getWeekDays(ctx);
            int listens = com.cynorra.tubespot.util.StreakManager.getWeekStat(ctx, com.cynorra.tubespot.util.StreakManager.STAT_LISTENS);
            int sugg = com.cynorra.tubespot.util.StreakManager.getWeekStat(ctx, com.cynorra.tubespot.util.StreakManager.STAT_SUGGESTIONS);
            int acc = com.cynorra.tubespot.util.StreakManager.getWeekStat(ctx, com.cynorra.tubespot.util.StreakManager.STAT_ACCEPTED);
            com.cynorra.tubespot.util.ShareCardUtil.share(ctx, com.cynorra.tubespot.util.ShareCardUtil.KIND_WRAPPED, uid,
                    getString(R.string.wrapped_kicker), getString(R.string.wrapped_big_fmt, days),
                    new String[]{
                            getString(R.string.wrapped_line_listens, listens),
                            getString(R.string.wrapped_line_suggestions, sugg),
                            getString(R.string.wrapped_line_accepted, acc),
                            getString(R.string.wrapped_line_streak, streak)});
        });

        view.findViewById(R.id.btnShareStreak).setOnClickListener(v ->
                com.cynorra.tubespot.util.ShareCardUtil.share(ctx, com.cynorra.tubespot.util.ShareCardUtil.KIND_STREAK, uid,
                        getString(R.string.streak_kicker), getString(R.string.streak_big_fmt, streak),
                        new String[]{getString(R.string.growth_best_fmt,
                                com.cynorra.tubespot.util.StreakManager.getLongest(ctx),
                                com.cynorra.tubespot.util.StreakManager.getTotalDays(ctx))}));

        view.findViewById(R.id.btnInviteFriend).setOnClickListener(v ->
                com.cynorra.tubespot.util.ReferralManager.shareInvite(ctx, uid, getString(R.string.invite_message)));

        view.findViewById(R.id.btnNowListening).setOnClickListener(v -> showNowListeningDialog(me));
    }

    /** Posts a short "listening now" status to the feed (manual, so it works without Spotify login). */
    private void showNowListeningDialog(FirebaseUser me) {
        if (me == null) return;
        final android.widget.EditText input = new android.widget.EditText(requireContext());
        input.setHint(R.string.now_listening_hint);
        input.setSingleLine(true);
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.now_listening_title)
                .setView(input)
                .setPositiveButton(R.string.btn_send, (d, w) -> {
                    String s = input.getText().toString().trim();
                    if (s.isEmpty()) return;
                    com.cynorra.tubespot.domain.model.Post post = new com.cynorra.tubespot.domain.model.Post(
                            me.getUid(),
                            me.getDisplayName() != null ? me.getDisplayName() : "TubeSpot",
                            me.getPhotoUrl() != null ? me.getPhotoUrl().toString() : "",
                            getString(R.string.now_listening_post_fmt, s),
                            com.cynorra.tubespot.util.CountryUtil.getCountryCode(requireContext()),
                            false);
                    FirebaseManager.getInstance().getDb().collection("posts").add(post)
                            .addOnSuccessListener(r -> {
                                if (isAdded()) Toast.makeText(getContext(), R.string.now_listening_posted, Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
