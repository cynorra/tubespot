package com.cynorra.tubespot.presentation.chat;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cynorra.tubespot.R;
import com.cynorra.tubespot.util.MotionUtils;
import com.google.android.material.imageview.ShapeableImageView;

public class ChatFragment extends Fragment {

    public static final String ARG_OTHER_USER_ID = "otherUserId";
    public static final String ARG_OTHER_USER_NAME = "otherUserName";
    public static final String ARG_OTHER_USER_PHOTO_URL = "otherUserPhotoUrl";

    private ChatViewModel viewModel;
    private final ChatAdapter adapter = new ChatAdapter();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        String otherUserId = args != null ? args.getString(ARG_OTHER_USER_ID) : null;
        String otherUserName = args != null ? args.getString(ARG_OTHER_USER_NAME) : null;
        String otherUserPhotoUrl = args != null ? args.getString(ARG_OTHER_USER_PHOTO_URL) : null;

        if (otherUserId == null) {
            Toast.makeText(getContext(), getString(R.string.chat_missing_user), Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        if (com.cynorra.tubespot.util.ModerationUtil.isBlocked(otherUserId)) {
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }
        view.findViewById(R.id.btnChatMore).setOnClickListener(v -> com.cynorra.tubespot.util.ModerationUtil.showActions(
                requireContext(), otherUserId, otherUserName, "chat",
                com.cynorra.tubespot.util.ChatUtils.buildChatId(com.google.firebase.auth.FirebaseAuth.getInstance().getUid(), otherUserId), null,
                () -> NavHostFragment.findNavController(this).popBackStack()));

        viewModel = new ViewModelProvider(this).get(ChatViewModel.class);
        adapter.setCurrentUserId(viewModel.getCurrentUserId());

        TextView tvChatUserName = view.findViewById(R.id.tvChatUserName);
        ShapeableImageView ivChatProfile = view.findViewById(R.id.ivChatProfile);
        ImageButton btnChatBack = view.findViewById(R.id.btnChatBack);
        ImageButton btnSendMessage = view.findViewById(R.id.btnSendMessage);
        EditText etMessageInput = view.findViewById(R.id.etMessageInput);
        RecyclerView rvMessages = view.findViewById(R.id.rvMessages);

        tvChatUserName.setText(otherUserName != null ? otherUserName : getString(R.string.default_user_name));
        if (otherUserPhotoUrl != null && !otherUserPhotoUrl.isEmpty()) {
            Glide.with(this).load(otherUserPhotoUrl).into(ivChatProfile);
        }

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(true);
        rvMessages.setLayoutManager(layoutManager);
        rvMessages.setAdapter(adapter);

        MotionUtils.attachPressScale(btnChatBack);
        MotionUtils.attachPressScale(btnSendMessage);

        ImageButton ibShareCurrentTrack = view.findViewById(R.id.ibShareCurrentTrack);
        if (ibShareCurrentTrack != null && !com.cynorra.tubespot.data.remote.SpotifyConfig.ENABLED) {
            // "Share what I'm playing" reads the Spotify-synced currentlyPlaying field.
            ibShareCurrentTrack.setVisibility(View.GONE);
        } else if (ibShareCurrentTrack != null) {
            MotionUtils.attachPressScale(ibShareCurrentTrack);
            ibShareCurrentTrack.setOnClickListener(v -> {
                String currentUid = viewModel.getCurrentUserId();
                if (currentUid == null) return;
                
                com.cynorra.tubespot.data.remote.FirebaseManager.getInstance().getDb()
                    .collection("users").document(currentUid).get()
                    .addOnSuccessListener(snapshot -> {
                        String song = snapshot.getString("currentlyPlaying");
                        String songUrl = snapshot.getString("currentlyPlayingUrl");
                        
                        if (song != null && !song.isEmpty()) {
                            String message = getString(R.string.chat_share_message, song);
                            if (songUrl != null && !songUrl.isEmpty()) {
                                message += "\n▶️ " + songUrl;
                            }
                            viewModel.sendMessage(message);
                        } else {
                            Toast.makeText(getContext(), getString(R.string.chat_no_playing), Toast.LENGTH_LONG).show();
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(getContext(), getString(R.string.chat_song_failed), Toast.LENGTH_SHORT).show());
            });
        }

        btnChatBack.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());

        btnSendMessage.setOnClickListener(v -> {
            String text = etMessageInput.getText().toString();
            if (!TextUtils.isEmpty(text.trim())) {
                viewModel.sendMessage(text);
                etMessageInput.setText("");
            }
        });

        viewModel.getMessagesLiveData().observe(getViewLifecycleOwner(), messages -> {
            adapter.setMessages(messages);
            if (messages != null && !messages.isEmpty()) {
                rvMessages.scrollToPosition(messages.size() - 1);
            }
        });

        viewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            if (error != null && getContext() != null) {
                Toast.makeText(getContext(), getString(R.string.chat_load_error), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.start(otherUserId);
    }
}
