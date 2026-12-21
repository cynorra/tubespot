package com.cynorra.tubespot.presentation.match;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.domain.model.Match;
import com.cynorra.tubespot.domain.model.User;
import com.cynorra.tubespot.util.InstagramStoryShareUtil;
import com.cynorra.tubespot.util.MotionUtils;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.imageview.ShapeableImageView;

public class MatchDetailBottomSheetFragment extends BottomSheetDialogFragment {

    private Match match;
    private OnStartChatListener chatListener;

    public interface OnStartChatListener {
        void onStartChat(Match match);
    }

    public static MatchDetailBottomSheetFragment newInstance(Match match) {
        MatchDetailBottomSheetFragment fragment = new MatchDetailBottomSheetFragment();
        fragment.match = match;
        return fragment;
    }

    public void setOnStartChatListener(OnStartChatListener listener) {
        this.chatListener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.layout_match_detail_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (match == null || match.getOtherUser() == null) {
            dismiss();
            return;
        }

        User otherUser = match.getOtherUser();

        ShapeableImageView ivPhoto = view.findViewById(R.id.ivMatchDetailPhoto);
        TextView tvName = view.findViewById(R.id.tvMatchDetailName);
        TextView tvScore = view.findViewById(R.id.tvMatchDetailScore);
        LinearLayout llPlaying = view.findViewById(R.id.llMatchPlaying);
        TextView tvPlayingTrack = view.findViewById(R.id.tvMatchPlayingTrack);
        TextView tvCommonArtists = view.findViewById(R.id.tvMatchCommonArtists);
        Button btnStartChat = view.findViewById(R.id.btnStartChat);
        Button btnShareMatchStory = view.findViewById(R.id.btnShareMatchStory);

        tvName.setText(otherUser.getName() != null ? otherUser.getName() : getString(R.string.match_unknown_user));
        tvScore.setText(getString(R.string.match_detail_score, match.getMatchScorePercentage()));
        view.findViewById(R.id.btnMatchReport).setOnClickListener(v -> com.cynorra.tubespot.util.ModerationUtil.showActions(
                requireContext(), otherUser.getId(), otherUser.getName(), "profile", otherUser.getId(), null,
                () -> {
                    if (getParentFragment() instanceof MatchFragment) {
                        ((MatchFragment) getParentFragment()).reloadMatches();
                    }
                    dismiss();
                }));

        if (otherUser.getPhotoUrl() != null && !otherUser.getPhotoUrl().isEmpty()) {
            Glide.with(this).load(otherUser.getPhotoUrl()).into(ivPhoto);
        }

        if (otherUser.getCurrentlyPlaying() != null && !otherUser.getCurrentlyPlaying().isEmpty()) {
            llPlaying.setVisibility(View.VISIBLE);
            tvPlayingTrack.setText(otherUser.getCurrentlyPlaying());
            View avatarRing = view.findViewById(R.id.flMatchAvatarRing);
            if (avatarRing != null) {
                MotionUtils.startPulse(avatarRing);
            }
        } else {
            llPlaying.setVisibility(View.GONE);
        }

        StringBuilder artistsText = new StringBuilder();
        if (otherUser.getTopArtists() != null && !otherUser.getTopArtists().isEmpty()) {
            artistsText.append(String.join(", ", otherUser.getTopArtists()));
        } else if (match.getLastMessage() != null) {
            artistsText.append(match.getLastMessage());
        } else {
            artistsText.append(getString(R.string.match_detail_fallback));
        }
        tvCommonArtists.setText(artistsText.toString());

        MotionUtils.attachPressScale(btnStartChat);
        MotionUtils.attachPressScale(btnShareMatchStory);

        btnStartChat.setOnClickListener(v -> {
            dismiss();
            if (chatListener != null) {
                chatListener.onStartChat(match);
            } else if (getParentFragment() instanceof OnStartChatListener) {
                // The listener field is lost when the sheet is recreated (e.g. rotation).
                ((OnStartChatListener) getParentFragment()).onStartChat(match);
            }
        });

        btnShareMatchStory.setOnClickListener(v -> {
            dismiss();
            InstagramStoryShareUtil.shareUserCardToInstagramStory(requireContext(), otherUser);
        });
    }
}
