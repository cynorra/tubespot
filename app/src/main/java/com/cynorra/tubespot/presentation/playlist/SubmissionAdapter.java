package com.cynorra.tubespot.presentation.playlist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.SongSubmission;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.List;

public class SubmissionAdapter extends RecyclerView.Adapter<SubmissionAdapter.SubmissionViewHolder> {

    public interface OnSubmissionInteractionListener {
        void onListenSong(SongSubmission submission);
        void onAccept(SongSubmission submission);
        void onReject(SongSubmission submission);
    }

    private final List<SongSubmission> submissions = new ArrayList<>();
    private final OnSubmissionInteractionListener listener;
    private final String currentUserId;

    public SubmissionAdapter(String currentUserId, OnSubmissionInteractionListener listener) {
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setSubmissions(List<SongSubmission> newSubmissions) {
        this.submissions.clear();
        if (newSubmissions != null) {
            for (SongSubmission submission : newSubmissions) {
                if (!com.cynorra.tubespot.util.ModerationUtil.isBlocked(submission.getApplicantId())) {
                    this.submissions.add(submission);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SubmissionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_song_submission, parent, false);
        return new SubmissionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubmissionViewHolder holder, int position) {
        SongSubmission item = submissions.get(position);
        holder.bind(item, currentUserId, listener);
    }

    @Override
    public int getItemCount() {
        return submissions.size();
    }

    static class SubmissionViewHolder extends RecyclerView.ViewHolder {
        private final ShapeableImageView ivApplicantPhoto;
        private final TextView tvApplicantName;
        private final TextView tvPlaylistTarget;
        private final TextView tvStatus;
        private final TextView tvSongTitle;
        private final TextView tvArtistName;
        private final TextView tvNote;
        private final LinearLayout layoutActionButtons;
        private final MaterialButton btnListenSong;
        private final MaterialButton btnReject;
        private final MaterialButton btnAccept;

        SubmissionViewHolder(@NonNull View itemView) {
            super(itemView);
            ivApplicantPhoto = itemView.findViewById(R.id.ivApplicantPhoto);
            tvApplicantName = itemView.findViewById(R.id.tvApplicantName);
            tvPlaylistTarget = itemView.findViewById(R.id.tvPlaylistTarget);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvSongTitle = itemView.findViewById(R.id.tvSongTitle);
            tvArtistName = itemView.findViewById(R.id.tvArtistName);
            tvNote = itemView.findViewById(R.id.tvNote);
            layoutActionButtons = itemView.findViewById(R.id.layoutActionButtons);
            btnListenSong = itemView.findViewById(R.id.btnListenSong);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnAccept = itemView.findViewById(R.id.btnAccept);
        }

        void bind(SongSubmission submission, String currentUserId, OnSubmissionInteractionListener listener) {
            tvApplicantName.setText(submission.getApplicantName() != null ? submission.getApplicantName() : "Sanatçı");
            tvPlaylistTarget.setText("Hedef: " + (submission.getPlaylistTitle() != null ? submission.getPlaylistTitle() : "Playlist"));
            tvSongTitle.setText("Şarkı: " + submission.getSongTitle());
            // Long-press to report or block the applicant.
            itemView.setOnLongClickListener(v -> {
                com.cynorra.tubespot.util.ModerationUtil.showActions(v.getContext(), submission.getApplicantId(),
                        submission.getApplicantName(), "submission", submission.getId(),
                        submission.getSongTitle() + " - " + submission.getNote(), () -> itemView.setVisibility(View.GONE));
                return true;
            });
            tvArtistName.setText("Sanatçı: " + submission.getArtistName());

            if (submission.getNote() != null && !submission.getNote().isEmpty()) {
                tvNote.setVisibility(View.VISIBLE);
                tvNote.setText("Not: " + submission.getNote());
            } else {
                tvNote.setVisibility(View.GONE);
            }

            if (submission.getApplicantPhotoUrl() != null && !submission.getApplicantPhotoUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(submission.getApplicantPhotoUrl())
                        .placeholder(R.drawable.ic_nav_profile)
                        .into(ivApplicantPhoto);
            } else {
                ivApplicantPhoto.setImageResource(R.drawable.ic_nav_profile);
            }

            // Status handling
            String status = submission.getStatus();
            if (SongSubmission.STATUS_ACCEPTED.equals(status)) {
                tvStatus.setText("Kabul Edildi (+25)");
                tvStatus.setTextColor(0xFF1DB954);
            } else if (SongSubmission.STATUS_REJECTED.equals(status)) {
                tvStatus.setText("Reddedildi");
                tvStatus.setTextColor(0xFFB00020);
            } else {
                tvStatus.setText("Beklemede");
                tvStatus.setTextColor(0xFFD99B00);
            }

            // Only curator can accept or reject, and only if pending
            boolean isCurator = currentUserId != null && currentUserId.equals(submission.getPlaylistOwnerId());
            boolean isPending = SongSubmission.STATUS_PENDING.equals(status);

            btnAccept.setVisibility(isCurator && isPending ? View.VISIBLE : View.GONE);
            btnReject.setVisibility(isCurator && isPending ? View.VISIBLE : View.GONE);

            btnListenSong.setOnClickListener(v -> {
                if (listener != null) listener.onListenSong(submission);
            });

            btnAccept.setOnClickListener(v -> {
                if (listener != null) listener.onAccept(submission);
            });

            btnReject.setOnClickListener(v -> {
                if (listener != null) listener.onReject(submission);
            });
        }
    }
}
