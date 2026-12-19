package com.cynorra.tubespot.util;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cynorra.tubespot.domain.model.Concert;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Real concert check-ins with a "vibe". One doc per (concert, user) in {@code concert_checkins},
 * id = concertId_uid, so a user can change their vibe or leave but never double-count.
 */
public final class ConcertCheckInManager {

    public static final String COLLECTION = "concert_checkins";
    /** Order matters: index is shared by {@link #VIBE_EMOJI} and the vibe_* string resources. */
    public static final String[] VIBE_KEYS = {"fire", "emotional", "dance", "sing", "chill"};
    public static final String[] VIBE_EMOJI = {"\uD83D\uDD25", "\uD83D\uDE2D", "\uD83D\uDD7A", "\uD83C\uDFA4", "\uD83D\uDE0C"};

    /** Firestore whereIn accepts at most 30 values per query. */
    private static final int CHUNK = 30;

    private ConcertCheckInManager() {}

    /** Aggregated check-ins for one concert. */
    public static class Stats {
        public int count;
        public final int[] vibeCounts = new int[VIBE_KEYS.length];
        /** The signed-in user's own vibe key, or null if they have not checked in. */
        @Nullable public String myVibe;

        /** Index of the most common vibe, or -1 when nobody has checked in. */
        public int topVibeIndex() {
            int best = -1;
            for (int i = 0; i < vibeCounts.length; i++) {
                if (vibeCounts[i] > 0 && (best < 0 || vibeCounts[i] > vibeCounts[best])) best = i;
            }
            return best;
        }
    }

    public interface StatsListener {
        void onStats(@NonNull Map<String, Stats> statsByConcertId);
    }

    public static int vibeIndex(@Nullable String key) {
        for (int i = 0; i < VIBE_KEYS.length; i++) if (VIBE_KEYS[i].equals(key)) return i;
        return -1;
    }

    @Nullable
    public static String currentUid() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        return u != null ? u.getUid() : null;
    }

    private static boolean validId(@Nullable String id) {
        return id != null && !id.isEmpty() && id.indexOf('/') < 0;
    }

    /** Creates or updates the user's check-in. Calls onDone(true) on success. */
    public static void checkIn(@NonNull Concert concert, @NonNull String vibeKey, @Nullable String note,
                               @NonNull java.util.function.Consumer<Boolean> onDone) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || !validId(concert.getId()) || vibeIndex(vibeKey) < 0) {
            onDone.accept(false);
            return;
        }
        String cleanNote = note == null ? "" : note.trim();
        if (cleanNote.length() > 140) cleanNote = cleanNote.substring(0, 140);

        Map<String, Object> m = new HashMap<>();
        m.put("concertId", concert.getId());
        m.put("concertName", concert.getName());
        m.put("venue", concert.getVenue() != null ? concert.getVenue() : "");
        m.put("date", concert.getDate() != null ? concert.getDate() : "");
        m.put("userId", user.getUid());
        m.put("userName", user.getDisplayName() != null && !user.getDisplayName().isEmpty()
                ? user.getDisplayName() : "TubeSpot");
        m.put("vibe", vibeKey);
        m.put("note", cleanNote);
        m.put("createdAt", FieldValue.serverTimestamp());

        FirebaseFirestore.getInstance().collection(COLLECTION)
                .document(concert.getId() + "_" + user.getUid())
                .set(m)
                .addOnSuccessListener(v -> onDone.accept(true))
                .addOnFailureListener(e -> onDone.accept(false));
    }

    public static void leave(@NonNull Concert concert, @NonNull java.util.function.Consumer<Boolean> onDone) {
        String uid = currentUid();
        if (uid == null || !validId(concert.getId())) {
            onDone.accept(false);
            return;
        }
        FirebaseFirestore.getInstance().collection(COLLECTION)
                .document(concert.getId() + "_" + uid)
                .delete()
                .addOnSuccessListener(v -> onDone.accept(true))
                .addOnFailureListener(e -> onDone.accept(false));
    }

    /**
     * Live stats for the given concerts. Returns a Runnable that removes every listener.
     * Concerts are queried in chunks of 30 (Firestore whereIn limit) and merged.
     */
    public static Runnable listen(@NonNull List<Concert> concerts, @NonNull StatsListener listener) {
        final String uid = currentUid();
        List<String> ids = new ArrayList<>();
        for (Concert c : concerts) if (validId(c.getId()) && !ids.contains(c.getId())) ids.add(c.getId());

        final List<ListenerRegistration> regs = new ArrayList<>();
        final int chunks = (ids.size() + CHUNK - 1) / CHUNK;
        final List<List<DocumentSnapshot>> perChunk = new ArrayList<>();
        for (int i = 0; i < chunks; i++) perChunk.add(new ArrayList<>());

        if (chunks == 0) {
            listener.onStats(new HashMap<>());
            return () -> {};
        }

        for (int i = 0; i < chunks; i++) {
            final int idx = i;
            List<String> part = ids.subList(i * CHUNK, Math.min(ids.size(), (i + 1) * CHUNK));
            regs.add(FirebaseFirestore.getInstance().collection(COLLECTION)
                    .whereIn("concertId", new ArrayList<>(part))
                    .addSnapshotListener((snap, err) -> {
                        if (snap == null) return;
                        perChunk.set(idx, snap.getDocuments());
                        Map<String, Stats> out = new HashMap<>();
                        for (List<DocumentSnapshot> docs : perChunk) {
                            for (DocumentSnapshot d : docs) {
                                String cid = d.getString("concertId");
                                String vibe = d.getString("vibe");
                                if (cid == null) continue;
                                Stats s = out.get(cid);
                                if (s == null) { s = new Stats(); out.put(cid, s); }
                                s.count++;
                                int vi = vibeIndex(vibe);
                                if (vi >= 0) s.vibeCounts[vi]++;
                                if (uid != null && uid.equals(d.getString("userId"))) s.myVibe = vibe;
                            }
                        }
                        listener.onStats(out);
                    }));
        }

        return () -> { for (ListenerRegistration r : regs) r.remove(); };
    }
}
