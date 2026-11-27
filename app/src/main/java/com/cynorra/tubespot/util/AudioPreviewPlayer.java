package com.cynorra.tubespot.util;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;

import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.domain.model.DeezerTrack;
import com.google.firebase.auth.FirebaseUser;

import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Lightweight in-app 30-second MP3 preview player (zero extra SDKs).
 * Powers the persistent MiniPlayer in MainActivity, Feed trending/track cards,
 * Daily Song Battle, and Community Playlist submission previews, and syncs
 * "currentlyPlaying" to Firestore so Same-Song Matching works without Spotify.
 */
public final class AudioPreviewPlayer {

    public enum State { IDLE, LOADING, PLAYING, PAUSED }

    public interface Listener {
        void onPlaybackChanged(DeezerTrack track, State state, int progressPermille);
    }

    private static final AudioPreviewPlayer INSTANCE = new AudioPreviewPlayer();

    private MediaPlayer mediaPlayer;
    private DeezerTrack currentTrack;
    private State state = State.IDLE;
    private final CopyOnWriteArraySet<Listener> listeners = new CopyOnWriteArraySet<>();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable progressTicker = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && state == State.PLAYING) {
                try {
                    int dur = mediaPlayer.getDuration();
                    int pos = mediaPlayer.getCurrentPosition();
                    int permille = dur > 0 ? Math.min(1000, Math.max(0, (int) ((pos * 1000L) / dur))) : 0;
                    notifyListeners(permille);
                } catch (Exception ignored) {
                }
                handler.postDelayed(this, 250);
            }
        }
    };

    private AudioPreviewPlayer() {}

    public static AudioPreviewPlayer getInstance() {
        return INSTANCE;
    }

    public void addListener(Listener l) {
        if (l != null) {
            listeners.add(l);
            l.onPlaybackChanged(currentTrack, state, 0);
        }
    }

    public void removeListener(Listener l) {
        if (l != null) listeners.remove(l);
    }

    public DeezerTrack getCurrentTrack() {
        return currentTrack;
    }

    public State getState() {
        return state;
    }

    public boolean isPlayingTrack(String previewUrl) {
        return state == State.PLAYING && currentTrack != null
                && previewUrl != null && previewUrl.equals(currentTrack.previewUrl);
    }

    public void toggle(DeezerTrack track) {
        if (track == null || track.previewUrl == null || track.previewUrl.isEmpty()) return;
        if (currentTrack != null && track.previewUrl.equals(currentTrack.previewUrl)) {
            if (state == State.PLAYING) {
                pause();
                return;
            } else if (state == State.PAUSED && mediaPlayer != null) {
                try {
                    mediaPlayer.start();
                    state = State.PLAYING;
                    notifyListeners(0);
                    handler.post(progressTicker);
                    return;
                } catch (Exception ignored) {
                }
            }
        }
        play(track);
    }

    public void play(DeezerTrack track) {
        if (track == null || track.previewUrl == null || track.previewUrl.isEmpty()) return;
        releasePlayerOnly();
        currentTrack = track;
        state = State.LOADING;
        notifyListeners(0);

        syncCurrentlyPlaying(track.displayLabel());

        try {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build());
            mediaPlayer.setDataSource(track.previewUrl);
            mediaPlayer.setOnPreparedListener(mp -> {
                if (mp != mediaPlayer) return;
                mp.start();
                state = State.PLAYING;
                notifyListeners(0);
                handler.removeCallbacks(progressTicker);
                handler.post(progressTicker);
            });
            mediaPlayer.setOnCompletionListener(mp -> {
                if (mp != mediaPlayer) return;
                state = State.PAUSED;
                handler.removeCallbacks(progressTicker);
                notifyListeners(1000);
            });
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                if (mp == mediaPlayer) {
                    stop();
                }
                return true;
            });
            mediaPlayer.prepareAsync();
        } catch (Exception e) {
            stop();
        }
    }

    public void pause() {
        handler.removeCallbacks(progressTicker);
        if (mediaPlayer != null && state == State.PLAYING) {
            try {
                mediaPlayer.pause();
                state = State.PAUSED;
                notifyListeners(0);
            } catch (Exception ignored) {
            }
        }
    }

    public void stop() {
        releasePlayerOnly();
        currentTrack = null;
        state = State.IDLE;
        notifyListeners(0);
    }

    private void releasePlayerOnly() {
        handler.removeCallbacks(progressTicker);
        if (mediaPlayer != null) {
            try {
                mediaPlayer.reset();
                mediaPlayer.release();
            } catch (Exception ignored) {
            }
            mediaPlayer = null;
        }
    }

    private void notifyListeners(int progressPermille) {
        for (Listener l : listeners) {
            l.onPlaybackChanged(currentTrack, state, progressPermille);
        }
    }

    private void syncCurrentlyPlaying(String label) {
        try {
            FirebaseUser user = FirebaseManager.getInstance().getAuth().getCurrentUser();
            if (user == null || label == null || label.isEmpty()) return;
            FirebaseManager.getInstance().getDb()
                    .collection("users").document(user.getUid())
                    .update("currentlyPlaying", label);
        } catch (Exception ignored) {
        }
    }
}
