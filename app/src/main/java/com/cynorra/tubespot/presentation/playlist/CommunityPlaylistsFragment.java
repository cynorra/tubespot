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
import com.cynorra.tubespot.util.ShareCardUtil;
import com.cynorra.tubespot.util.SpotifyLinkUtil;
import com.cynorra.tubespot.util.StreakManager;
import com.cynorra.tubespot.util.ReferralManager;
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

            @Override
            public void onLikeClicked(SharedPlaylist playlist) {
                toggleLike(playlist);
            }

            @Override
            public void onCommentsClicked(SharedPlaylist playlist) {
                showCommentsDialog(playlist);
            }

            @Override
            public void onFollowClicked(SharedPlaylist playlist) {
                toggleFollow(playlist);
            }

            @Override
            public void onShareClicked(SharedPlaylist playlist) {
                sharePlaylistCard(playlist);
            }
        });

        submissionAdapter = new SubmissionAdapter(currentUserId, new SubmissionAdapter.OnSubmissionInteractionListener() {
            @Override
            public void onListenSong(SongSubmission submission) {
                if (submission.getPreviewUrl() != null && !submission.getPreviewUrl().isEmpty()) {
                    com.cynorra.tubespot.domain.model.DeezerTrack dt = new com.cynorra.tubespot.domain.model.DeezerTrack(
                            submission.getId(), submission.getSongTitle(), submission.getArtistName(),
                            submission.getCoverUrl(), submission.getPreviewUrl(), submission.getSongSpotifyUrl());
                    com.cynorra.tubespot.util.AudioPreviewPlayer.getInstance().toggle(dt);
                } else if (submission.getSongSpotifyUrl() != null && !submission.getSongSpotifyUrl().isEmpty()) {
                    openSpotifyUrl(submission.getSongSpotifyUrl());
                } else {
                    // Quick Deezer preview lookup fallback by title + artist
                    com.cynorra.tubespot.data.remote.DeezerCatalogService.searchTracks(
                            submission.getSongTitle() + " " + submission.getArtistName(), 1, tracks -> {
                                if (isAdded() && tracks != null && !tracks.isEmpty()) {
                                    com.cynorra.tubespot.util.AudioPreviewPlayer.getInstance().toggle(tracks.get(0));
                                } else if (isAdded()) {
                                    Toast.makeText(getContext(), R.string.song_search_no_results, Toast.LENGTH_SHORT).show();
                                }
                            });
                }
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
                        loadUserState();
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
        if (getContext() == null) return;
        StreakManager.increment(getContext(), StreakManager.STAT_LISTENS);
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
        showPlaylistTracksDialog(playlist);
    }

    /** Shows all accepted community songs inside this playlist with 1-tap 30s in-app audio preview! */
    private void showPlaylistTracksDialog(SharedPlaylist playlist) {
        if (getContext() == null || playlist.getId() == null) return;
        db.collection("song_submissions")
                .whereEqualTo("playlistId", playlist.getId())
                .limit(50)
                .get()
                .addOnSuccessListener(qs -> {
                    if (!isAdded() || getContext() == null) return;
                    List<SongSubmission> accepted = new ArrayList<>();
                    for (QueryDocumentSnapshot d : qs) {
                        SongSubmission s = d.toObject(SongSubmission.class);
                        s.setId(d.getId());
                        if (SongSubmission.STATUS_ACCEPTED.equals(s.getStatus())) {
                            accepted.add(s);
                        }
                    }
                    AlertDialog.Builder b = new AlertDialog.Builder(requireContext())
                            .setTitle("🎵 " + playlist.getTitle());
                    if (accepted.isEmpty()) {
                        b.setMessage(R.string.playlist_no_accepted_tracks);
                    } else {
                        String[] labels = new String[accepted.size()];
                        for (int i = 0; i < accepted.size(); i++) {
                            SongSubmission s = accepted.get(i);
                            labels[i] = "▶  " + s.getSongTitle() + " — " + s.getArtistName();
                        }
                        b.setItems(labels, (dialog, which) -> {
                            SongSubmission chosen = accepted.get(which);
                            if (chosen.getPreviewUrl() != null && !chosen.getPreviewUrl().isEmpty()) {
                                com.cynorra.tubespot.util.AudioPreviewPlayer.getInstance().toggle(
                                        new com.cynorra.tubespot.domain.model.DeezerTrack(
                                                chosen.getId(), chosen.getSongTitle(), chosen.getArtistName(),
                                                chosen.getCoverUrl(), chosen.getPreviewUrl(), chosen.getSongSpotifyUrl()));
                            } else {
                                com.cynorra.tubespot.data.remote.DeezerCatalogService.searchTracks(
                                        chosen.getSongTitle() + " " + chosen.getArtistName(), 1, tracks -> {
                                            if (isAdded() && tracks != null && !tracks.isEmpty()) {
                                                com.cynorra.tubespot.util.AudioPreviewPlayer.getInstance().toggle(tracks.get(0));
                                            } else if (chosen.getSongSpotifyUrl() != null && !chosen.getSongSpotifyUrl().isEmpty()) {
                                                openSpotifyUrl(chosen.getSongSpotifyUrl());
                                            }
                                        });
                            }
                        });
                    }
                    b.setPositiveButton(R.string.btn_submit_song_short, (d, w) -> showSubmitSongDialog(playlist));
                    if (playlist.getSpotifyUrl() != null && !playlist.getSpotifyUrl().trim().isEmpty()) {
                        b.setNeutralButton(R.string.playlist_open_spotify, (d, w) -> openSpotifyUrl(playlist.getSpotifyUrl()));
                    }
                    b.setNegativeButton(android.R.string.cancel, null);
                    b.show();
                });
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

            if (title.isEmpty() && url.isEmpty()) {
                Toast.makeText(getContext(), R.string.playlist_title_or_link_required, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!url.isEmpty()) {
                SpotifyLinkUtil.Parsed parsed = SpotifyLinkUtil.parse(url);
                if (parsed == null || !"playlist".equals(parsed.type)) {
                    Toast.makeText(getContext(), R.string.playlist_invalid_link, Toast.LENGTH_LONG).show();
                    return;
                }
                btnConfirm.setEnabled(false);
                final String canonicalUrl = parsed.url;
                new Thread(() -> {
                    SpotifyLinkUtil.Meta meta = SpotifyLinkUtil.fetchOEmbed(canonicalUrl);
                    if (getActivity() == null) return;
                    getActivity().runOnUiThread(() -> {
                        if (!isAdded()) return;
                        finishSharePlaylist(dialog, btnConfirm, title, canonicalUrl, meta, genre, desc);
                    });
                }).start();
            } else {
                // Native TubeSpot community playlist (no Spotify link required!)
                btnConfirm.setEnabled(false);
                finishSharePlaylist(dialog, btnConfirm, title, "", null, genre, desc);
            }
        });

        dialog.show();
    }

    private void finishSharePlaylist(AlertDialog dialog, MaterialButton btnConfirm, String titleIn, String url,
                                     SpotifyLinkUtil.Meta meta, String genre, String desc) {
        final String title = !titleIn.isEmpty() ? titleIn
                : (meta != null && meta.title != null && !meta.title.isEmpty() ? meta.title : "Playlist");
        final String cover = (meta != null && meta.thumbnailUrl != null && !meta.thumbnailUrl.isEmpty())
                ? meta.thumbnailUrl : currentUserPhotoUrl;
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
                            cover,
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
                                StreakManager.increment(requireContext(), StreakManager.STAT_SHARED);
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
    }

    private void showSubmitSongDialog(SharedPlaylist playlist) {
        if (getContext() == null) return;

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_submit_song, null);
        TextView tvTarget = dialogView.findViewById(R.id.tvTargetPlaylistName);
        TextInputEditText etSongSearch = dialogView.findViewById(R.id.etSongSearch);
        MaterialButton btnSearchSong = dialogView.findViewById(R.id.btnSearchSong);
        TextInputEditText etSongTitle = dialogView.findViewById(R.id.etSongTitle);
        TextInputEditText etArtistName = dialogView.findViewById(R.id.etArtistName);
        TextInputEditText etSongUrl = dialogView.findViewById(R.id.etSongUrl);
        TextInputEditText etNote = dialogView.findViewById(R.id.etSubmissionNote);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancelSubmit);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnConfirmSubmit);

        tvTarget.setText(getString(R.string.target_playlist_fmt, playlist.getTitle()));

        final String[] pickedPreviewUrl = {""};
        final String[] pickedCoverUrl = {""};
        if (btnSearchSong != null && etSongSearch != null) {
            btnSearchSong.setOnClickListener(v -> {
                String q = etSongSearch.getText() != null ? etSongSearch.getText().toString().trim() : "";
                if (q.isEmpty()) return;
                btnSearchSong.setEnabled(false);
                com.cynorra.tubespot.data.remote.DeezerCatalogService.searchTracks(q, 5, results -> {
                    btnSearchSong.setEnabled(true);
                    if (!isAdded() || results == null || results.isEmpty()) {
                        if (isAdded()) Toast.makeText(getContext(), R.string.song_search_no_results, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String[] labels = new String[results.size()];
                    for (int i = 0; i < results.size(); i++) labels[i] = results.get(i).displayLabel();
                    new AlertDialog.Builder(requireContext())
                            .setTitle(R.string.pick_song_title)
                            .setItems(labels, (d, idx) -> {
                                com.cynorra.tubespot.domain.model.DeezerTrack t = results.get(idx);
                                etSongTitle.setText(t.title);
                                etArtistName.setText(t.artist);
                                pickedPreviewUrl[0] = t.previewUrl;
                                pickedCoverUrl[0] = t.coverUrl;
                                com.cynorra.tubespot.util.AudioPreviewPlayer.getInstance().play(t);
                            })
                            .show();
                });
            });
        }

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            String songTitle = etSongTitle.getText() != null ? etSongTitle.getText().toString().trim() : "";
            String artistName = etArtistName.getText() != null ? etArtistName.getText().toString().trim() : "";
            String songUrlRaw = etSongUrl.getText() != null ? etSongUrl.getText().toString().trim() : "";
            String note = etNote.getText() != null ? etNote.getText().toString().trim() : "";

            if (songTitle.isEmpty() || artistName.isEmpty()) {
                Toast.makeText(getContext(), R.string.fill_required_song_fields, Toast.LENGTH_SHORT).show();
                return;
            }
            String songUrlFinal = "";
            if (!songUrlRaw.isEmpty()) {
                SpotifyLinkUtil.Parsed song = SpotifyLinkUtil.parse(songUrlRaw);
                if (song == null || "playlist".equals(song.type)) {
                    Toast.makeText(getContext(), R.string.song_invalid_link, Toast.LENGTH_LONG).show();
                    return;
                }
                songUrlFinal = song.url;
            }
            final String finalUrl = songUrlFinal;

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
                            finalUrl,
                            note
                    );
                    submission.setPreviewUrl(pickedPreviewUrl[0]);
                    submission.setCoverUrl(pickedCoverUrl[0]);

                    db.collection("song_submissions")
                            .add(submission)
                            .addOnSuccessListener(doc -> {
                                dialog.dismiss();
                                if (getContext() != null) StreakManager.increment(getContext(), StreakManager.STAT_SUGGESTIONS);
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
        // Status and the applicant's reward go in one batch; firestore.rules only allows the pair.
        com.google.firebase.firestore.WriteBatch batch = db.batch();
        batch.update(docRef, "status", SongSubmission.STATUS_ACCEPTED);
        String applicantId = submission.getApplicantId();
        if (applicantId != null && !applicantId.equals(currentUserId)) {
            batch.update(db.collection("users").document(applicantId),
                    "points", com.google.firebase.firestore.FieldValue.increment(PointsManager.REWARD_ACCEPTED_SUBMISSION),
                    "lastRewardId", submission.getId());
        }
        // A deleted applicant profile would fail the batch, so still record the decision then.
        com.google.android.gms.tasks.Task<Void> commit = batch.commit();
        commit.addOnFailureListener(e -> docRef.update("status", SongSubmission.STATUS_ACCEPTED)
                .addOnSuccessListener(v -> loadSubmissions()));
        commit.addOnSuccessListener(aVoid -> {

            if (getContext() != null) StreakManager.increment(getContext(), StreakManager.STAT_ACCEPTED);
            if (isAdded()) Toast.makeText(getContext(), R.string.submission_accepted_toast, Toast.LENGTH_LONG).show();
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

    // ---- Social layer: likes, follows, comments, share card -----------------------------------
    // Docs: playlist_likes/{playlistId_uid}, playlist_follows/{playlistId_uid}, playlist_comments/{auto}.
    // Counters on shared_playlists are updated by Cloud Functions; see functions/index.js.

    private void loadUserState() {
        if (currentUserId.isEmpty()) return;
        final java.util.Set<String> liked = new java.util.HashSet<>();
        final java.util.Set<String> followed = new java.util.HashSet<>();
        db.collection("playlist_likes").whereEqualTo("userId", currentUserId).limit(300).get()
                .addOnSuccessListener(ls -> {
                    for (QueryDocumentSnapshot d : ls) liked.add(String.valueOf(d.get("playlistId")));
                    db.collection("playlist_follows").whereEqualTo("userId", currentUserId).limit(300).get()
                            .addOnSuccessListener(fs -> {
                                for (QueryDocumentSnapshot d : fs) followed.add(String.valueOf(d.get("playlistId")));
                                if (isAdded()) playlistAdapter.setUserState(liked, followed);
                            });
                });
    }

    private void toggleLike(SharedPlaylist playlist) {
        if (currentUserId.isEmpty() || playlist.getId() == null) return;
        boolean nowLiked = playlistAdapter.toggleLiked(playlist.getId());
        DocumentReference ref = db.collection("playlist_likes").document(playlist.getId() + "_" + currentUserId);
        if (nowLiked) {
            java.util.Map<String, Object> m = new java.util.HashMap<>();
            m.put("playlistId", playlist.getId());
            m.put("userId", currentUserId);
            m.put("ownerId", playlist.getCreatorId());
            m.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
            ref.set(m).addOnFailureListener(e -> playlistAdapter.toggleLiked(playlist.getId()));
        } else {
            ref.delete().addOnFailureListener(e -> playlistAdapter.toggleLiked(playlist.getId()));
        }
    }

    private void toggleFollow(SharedPlaylist playlist) {
        if (currentUserId.isEmpty() || playlist.getId() == null) return;
        boolean nowFollowing = playlistAdapter.toggleFollowed(playlist.getId());
        DocumentReference ref = db.collection("playlist_follows").document(playlist.getId() + "_" + currentUserId);
        if (nowFollowing) {
            java.util.Map<String, Object> m = new java.util.HashMap<>();
            m.put("playlistId", playlist.getId());
            m.put("userId", currentUserId);
            m.put("ownerId", playlist.getCreatorId());
            m.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
            ref.set(m).addOnFailureListener(e -> playlistAdapter.toggleFollowed(playlist.getId()));
        } else {
            ref.delete().addOnFailureListener(e -> playlistAdapter.toggleFollowed(playlist.getId()));
        }
    }

    private void showCommentsDialog(SharedPlaylist playlist) {
        if (getContext() == null || playlist.getId() == null) return;
        android.content.Context ctx = getContext();
        float density = ctx.getResources().getDisplayMetrics().density;
        int pad = (int) (16 * density);

        android.widget.LinearLayout root = new android.widget.LinearLayout(ctx);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, 0);

        android.widget.ScrollView scroll = new android.widget.ScrollView(ctx);
        android.widget.LinearLayout list = new android.widget.LinearLayout(ctx);
        list.setOrientation(android.widget.LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (260 * density)));

        final TextInputEditText input = new TextInputEditText(ctx);
        input.setHint(R.string.comment_hint);
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(300)});
        root.addView(input);

        // No composite index needed: filter by playlistId, sort newest-first on the client.
        db.collection("playlist_comments").whereEqualTo("playlistId", playlist.getId())
                .limit(50).get().addOnSuccessListener(qs -> {
                    List<QueryDocumentSnapshot> docs = new ArrayList<>();
                    for (QueryDocumentSnapshot d : qs) docs.add(d);
                    java.util.Collections.sort(docs, (a, b) -> {
                        com.google.firebase.Timestamp ta = a.getTimestamp("createdAt");
                        com.google.firebase.Timestamp tb = b.getTimestamp("createdAt");
                        if (ta == null || tb == null) return 0;
                        return tb.compareTo(ta);
                    });
                    if (docs.isEmpty()) {
                        TextView empty = new TextView(ctx);
                        empty.setText(R.string.comments_empty);
                        list.addView(empty);
                    }
                    for (QueryDocumentSnapshot d : docs) {
                        TextView tv = new TextView(ctx);
                        tv.setPadding(0, pad / 3, 0, pad / 3);
                        if (com.cynorra.tubespot.util.ModerationUtil.isBlocked(d.getString("userId"))) continue;
                        tv.setText(d.getString("userName") + ": " + d.getString("text"));
                        // Tap someone else's comment to report it or block its author.
                        tv.setOnClickListener(v -> com.cynorra.tubespot.util.ModerationUtil.showActions(ctx, d.getString("userId"),
                                d.getString("userName"), "comment", d.getId(), d.getString("text"),
                                () -> tv.setVisibility(View.GONE)));
                        list.addView(tv);
                    }
                });

        new AlertDialog.Builder(ctx)
                .setTitle(R.string.comments_title)
                .setView(root)
                .setPositiveButton(R.string.btn_send, (d, w) -> {
                    String text = input.getText() != null ? input.getText().toString().trim() : "";
                    if (text.isEmpty() || currentUserId.isEmpty()) return;
                    if (com.cynorra.tubespot.util.ProfanityFilterUtil.containsProfanity(text)) return;
                    java.util.Map<String, Object> m = new java.util.HashMap<>();
                    m.put("playlistId", playlist.getId());
                    m.put("ownerId", playlist.getCreatorId());
                    m.put("userId", currentUserId);
                    m.put("userName", currentUserName);
                    m.put("text", text);
                    m.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
                    db.collection("playlist_comments").add(m);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** 9:16 share card for a community playlist; the caption carries the tracked invite link. */
    private void sharePlaylistCard(SharedPlaylist playlist) {
        if (getContext() == null) return;
        ShareCardUtil.share(getContext(), ShareCardUtil.KIND_PLAYLIST, currentUserId,
                getString(R.string.share_card_footer),
                playlist.getTitle() != null ? playlist.getTitle() : "Playlist",
                new String[]{playlist.getGenre() != null ? playlist.getGenre() : "",
                        getString(R.string.playlist_like_fmt, playlist.getLikeCount())});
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
