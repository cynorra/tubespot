package com.cynorra.tubespot.presentation.playlist;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.SharedPlaylist;
import com.cynorra.tubespot.domain.model.SongSubmission;
import com.cynorra.tubespot.util.PointsManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CommunityPlaylistsFragment extends Fragment {

    private TextView tvUserPoints;
    private TabLayout tabLayout;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvPlaylists;
    private RecyclerView rvSubmissions;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private ExtendedFloatingActionButton fabSharePlaylist;

    private PlaylistAdapter playlistAdapter;
    private SubmissionAdapter submissionAdapter;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUserId = "";
    private String currentUserName = "Kullanıcı";
    private String currentUserPhotoUrl = "";
    private int userPoints = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_community_playlists, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            currentUserId = user.getUid();
            currentUserName = user.getDisplayName() != null ? user.getDisplayName() : "Kullanıcı";
            currentUserPhotoUrl = user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "";
        }

        initViews(view);
        setupAdapters();
        setupListeners();
        loadUserPoints();
        loadPlaylists();
    }

    private void initViews(View view) {
        tvUserPoints = view.findViewById(R.id.tvUserPoints);
        tabLayout = view.findViewById(R.id.tabLayout);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        rvPlaylists = view.findViewById(R.id.rvPlaylists);
        rvSubmissions = view.findViewById(R.id.rvSubmissions);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        fabSharePlaylist = view.findViewById(R.id.fabSharePlaylist);

        androidx.appcompat.widget.Toolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> {
            try {
                androidx.navigation.fragment.NavHostFragment.findNavController(this).navigateUp();
            } catch (Exception e) {
                if (getActivity() != null) {
                    getActivity().onBackPressed();
                }
            }
        });
    }

    private void setupAdapters() {
        playlistAdapter = new PlaylistAdapter(new PlaylistAdapter.OnPlaylistInteractionListener() {
            @Override
            public void onListenClicked(SharedPlaylist playlist) {
                handleListenPlaylist(playlist);
            }

            @Override
            public void onSubmitSongClicked(SharedPlaylist playlist) {
                showSubmitSongDialog(playlist);
            }
        });

        submissionAdapter = new SubmissionAdapter(currentUserId, new SubmissionAdapter.OnSubmissionInteractionListener() {
            @Override
            public void onListenSong(SongSubmission submission) {
                openSpotifyUrl(submission.getSongSpotifyUrl());
            }

            @Override
            public void onAccept(SongSubmission submission) {
                handleAcceptSubmission(submission);
            }

            @Override
            public void onReject(SongSubmission submission) {
                handleRejectSubmission(submission);
            }
        });

        rvPlaylists.setLayoutManager(new LinearLayoutManager(getContext()));
        rvPlaylists.setAdapter(playlistAdapter);

        rvSubmissions.setLayoutManager(new LinearLayoutManager(getContext()));
        rvSubmissions.setAdapter(submissionAdapter);
    }

    private void setupListeners() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    rvPlaylists.setVisibility(View.VISIBLE);
                    rvSubmissions.setVisibility(View.GONE);
                    fabSharePlaylist.setVisibility(View.VISIBLE);
                    loadPlaylists();
                } else {
                    rvPlaylists.setVisibility(View.GONE);
                    rvSubmissions.setVisibility(View.VISIBLE);
                    fabSharePlaylist.setVisibility(View.GONE);
                    loadSubmissions();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        swipeRefresh.setOnRefreshListener(() -> {
            loadUserPoints();
            if (tabLayout.getSelectedTabPosition() == 0) {
                loadPlaylists();
            } else {
                loadSubmissions();
            }
        });

        fabSharePlaylist.setOnClickListener(v -> showSharePlaylistDialog());
    }

    private void loadUserPoints() {
        if (currentUserId.isEmpty()) return;

        PointsManager.getUserPoints(currentUserId, new PointsManager.PointsCallback() {
            @Override
            public void onSuccess(int currentPoints) {
                userPoints = currentPoints;
                if (isAdded() && tvUserPoints != null) {
                    tvUserPoints.setText(getString(R.string.points_badge_format, userPoints));
                }
            }

            @Override
            public void onError(String message) {}
        });
    }

    private void loadPlaylists() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);

        db.collection("shared_playlists")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    if (task.isSuccessful() && task.getResult() != null) {
                        List<SharedPlaylist> list = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            SharedPlaylist pl = doc.toObject(SharedPlaylist.class);
                            pl.setId(doc.getId());
                            list.add(pl);
                        }
                        playlistAdapter.setPlaylists(list);
                        if (list.isEmpty()) {
                            tvEmptyState.setText("Henüz paylaşılan bir playlist bulunamadı.\nİlk playlisti sen paylaş!");
                            tvEmptyState.setVisibility(View.VISIBLE);
                        }
                    } else {
                        tvEmptyState.setText("Playlistler yüklenemedi.");
                        tvEmptyState.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void loadSubmissions() {
        if (currentUserId.isEmpty()) return;

        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);

        // Fetch submissions where the current user is either playlist owner or applicant
        db.collection("song_submissions")
                .whereEqualTo("playlistOwnerId", currentUserId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    if (task.isSuccessful() && task.getResult() != null) {
                        List<SongSubmission> list = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            SongSubmission sub = doc.toObject(SongSubmission.class);
                            sub.setId(doc.getId());
                            list.add(sub);
                        }
                        submissionAdapter.setSubmissions(list);
                        if (list.isEmpty()) {
                            tvEmptyState.setText("Playlistlerinize henüz bir şarkı başvurusu yapılmamış.");
                            tvEmptyState.setVisibility(View.VISIBLE);
                        }
                    } else {
                        tvEmptyState.setText("Başvurular yüklenemedi.");
                        tvEmptyState.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void handleListenPlaylist(SharedPlaylist playlist) {
        // Reward user with +5 points for exploring community playlist
        if (!currentUserId.isEmpty()) {
            PointsManager.addPoints(currentUserId, PointsManager.REWARD_LISTEN_PLAYLIST, new PointsManager.PointsCallback() {
                @Override
                public void onSuccess(int currentPoints) {
                    userPoints = currentPoints;
                    if (isAdded() && tvUserPoints != null) {
                        tvUserPoints.setText(getString(R.string.points_badge_format, userPoints));
                        Toast.makeText(getContext(), getString(R.string.points_earned_listen, PointsManager.REWARD_LISTEN_PLAYLIST), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String message) {}
            });
        }
        openSpotifyUrl(playlist.getSpotifyUrl());
    }

    private void openSpotifyUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            Toast.makeText(getContext(), "Geçersiz Spotify bağlantısı", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.putExtra(Intent.EXTRA_REFERRER, Uri.parse("android-app://" + requireContext().getPackageName()));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Spotify açılamadı: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showSharePlaylistDialog() {
        if (getContext() == null) return;

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_share_playlist, null);
        TextInputEditText etTitle = dialogView.findViewById(R.id.etPlaylistTitle);
        TextInputEditText etUrl = dialogView.findViewById(R.id.etPlaylistUrl);
        TextInputEditText etGenre = dialogView.findViewById(R.id.etGenre);
        TextInputEditText etDesc = dialogView.findViewById(R.id.etPlaylistDesc);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancel);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnConfirmShare);

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
            String url = etUrl.getText() != null ? etUrl.getText().toString().trim() : "";
            String genre = etGenre.getText() != null ? etGenre.getText().toString().trim() : "";
            String desc = etDesc.getText() != null ? etDesc.getText().toString().trim() : "";

            if (title.isEmpty() || url.isEmpty()) {
                Toast.makeText(getContext(), "Lütfen başlık ve link alanlarını doldurun", Toast.LENGTH_SHORT).show();
                return;
            }

            // Deduct 50 points
            btnConfirm.setEnabled(false);
            PointsManager.checkBalanceAndDeduct(currentUserId, PointsManager.COST_SHARE_PLAYLIST, "Share Playlist", new PointsManager.CheckBalanceCallback() {
                @Override
                public void onResult(boolean hasEnough, int currentPoints) {
                    if (!hasEnough) {
                        btnConfirm.setEnabled(true);
                        showInsufficientPointsDialog(PointsManager.COST_SHARE_PLAYLIST, currentPoints);
                        return;
                    }

                    userPoints = currentPoints;
                    if (isAdded() && tvUserPoints != null) {
                        tvUserPoints.setText(getString(R.string.points_badge_format, userPoints));
                    }

                    // Save playlist to Firestore
                    SharedPlaylist pl = new SharedPlaylist(
                            "",
                            title,
                            desc,
                            url,
                            currentUserPhotoUrl,
                            currentUserId,
                            currentUserName,
                            currentUserPhotoUrl,
                            genre
                    );

                    db.collection("shared_playlists")
                            .add(pl)
                            .addOnSuccessListener(documentReference -> {
                                dialog.dismiss();
                                Toast.makeText(getContext(), getString(R.string.playlist_shared_success), Toast.LENGTH_SHORT).show();
                                loadPlaylists();
                            })
                            .addOnFailureListener(e -> {
                                btnConfirm.setEnabled(true);
                                Toast.makeText(getContext(), "Hata: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                }

                @Override
                public void onError(String message) {
                    btnConfirm.setEnabled(true);
                    Toast.makeText(getContext(), "Puan kontrolü başarısız: " + message, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void showSubmitSongDialog(SharedPlaylist playlist) {
        if (getContext() == null) return;

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_submit_song, null);
        TextView tvTarget = dialogView.findViewById(R.id.tvTargetPlaylistName);
        TextInputEditText etSongTitle = dialogView.findViewById(R.id.etSongTitle);
        TextInputEditText etArtistName = dialogView.findViewById(R.id.etArtistName);
        TextInputEditText etSongUrl = dialogView.findViewById(R.id.etSongUrl);
        TextInputEditText etNote = dialogView.findViewById(R.id.etSubmissionNote);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancelSubmit);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnConfirmSubmit);

        tvTarget.setText("Hedef Playlist: " + playlist.getTitle());

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            String songTitle = etSongTitle.getText() != null ? etSongTitle.getText().toString().trim() : "";
            String artistName = etArtistName.getText() != null ? etArtistName.getText().toString().trim() : "";
            String songUrl = etSongUrl.getText() != null ? etSongUrl.getText().toString().trim() : "";
            String note = etNote.getText() != null ? etNote.getText().toString().trim() : "";

            if (songTitle.isEmpty() || artistName.isEmpty() || songUrl.isEmpty()) {
                Toast.makeText(getContext(), "Lütfen tüm zorunlu alanları doldurun", Toast.LENGTH_SHORT).show();
                return;
            }

            btnConfirm.setEnabled(false);
            PointsManager.checkBalanceAndDeduct(currentUserId, PointsManager.COST_SUBMIT_SONG, "Submit Song", new PointsManager.CheckBalanceCallback() {
                @Override
                public void onResult(boolean hasEnough, int currentPoints) {
                    if (!hasEnough) {
                        btnConfirm.setEnabled(true);
                        showInsufficientPointsDialog(PointsManager.COST_SUBMIT_SONG, currentPoints);
                        return;
                    }

                    userPoints = currentPoints;
                    if (isAdded() && tvUserPoints != null) {
                        tvUserPoints.setText(getString(R.string.points_badge_format, userPoints));
                    }

                    SongSubmission submission = new SongSubmission(
                            "",
                            playlist.getId(),
                            playlist.getTitle(),
                            playlist.getCreatorId(),
                            currentUserId,
                            currentUserName,
                            currentUserPhotoUrl,
                            songTitle,
                            artistName,
                            songUrl,
                            note
                    );

                    db.collection("song_submissions")
                            .add(submission)
                            .addOnSuccessListener(doc -> {
                                dialog.dismiss();
                                Toast.makeText(getContext(), getString(R.string.submission_sent_success), Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                btnConfirm.setEnabled(true);
                                Toast.makeText(getContext(), "Başvuru gönderilemedi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                }

                @Override
                public void onError(String message) {
                    btnConfirm.setEnabled(true);
                    Toast.makeText(getContext(), "Puan kontrolü hatası: " + message, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void handleAcceptSubmission(SongSubmission submission) {
        if (submission.getId() == null || submission.getId().isEmpty()) return;

        DocumentReference docRef = db.collection("song_submissions").document(submission.getId());
        docRef.update("status", SongSubmission.STATUS_ACCEPTED).addOnSuccessListener(aVoid -> {
            // Reward applicant user with +25 points
            PointsManager.addPoints(submission.getApplicantId(), PointsManager.REWARD_ACCEPTED_SUBMISSION, new PointsManager.PointsCallback() {
                @Override
                public void onSuccess(int currentPoints) {}

                @Override
                public void onError(String message) {}
            });

            Toast.makeText(getContext(), "Şarkı kabul edildi! Sanatçıya +25 puan ödülü verildi.", Toast.LENGTH_SHORT).show();
            loadSubmissions();
        });
    }

    private void handleRejectSubmission(SongSubmission submission) {
        if (submission.getId() == null || submission.getId().isEmpty()) return;

        DocumentReference docRef = db.collection("song_submissions").document(submission.getId());
        docRef.update("status", SongSubmission.STATUS_REJECTED).addOnSuccessListener(aVoid -> {
            Toast.makeText(getContext(), "Başvuru reddedildi.", Toast.LENGTH_SHORT).show();
            loadSubmissions();
        });
    }

    private void showInsufficientPointsDialog(int cost, int current) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle(R.string.insufficient_points_title)
                .setMessage(getString(R.string.insufficient_points_msg, cost, current))
                .setPositiveButton("Tamam", null)
                .show();
    }
}
