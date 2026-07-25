package com.cynorra.tubespot.data.repository;

import android.util.Log;
import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.remote.RetrofitClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SpotifyRepository {

    /** Caps how many of the user's most-frequent artist genres we keep for matching. */
    private static final int MAX_TOP_GENRES = 8;

    public interface SyncCallback {
        void onSuccess();
        void onError(String message);
    }

    public void syncUserDataToFirebase(String accessToken, String firebaseUserId, SyncCallback callback) {
        String authHeader = "Bearer " + accessToken;

        // Fetch Profile
        RetrofitClient.getSpotifyApi().getCurrentUserProfile(authHeader).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject profile = response.body();
                    String name = profile.has("display_name") && !profile.get("display_name").isJsonNull() ? profile.get("display_name").getAsString() : "Spotify User";
                    String photoUrl = "";
                    if (profile.has("images")) {
                        JsonArray images = profile.getAsJsonArray("images");
                        if (images.size() > 0) {
                            photoUrl = images.get(0).getAsJsonObject().get("url").getAsString();
                        }
                    }

                    Map<String, Object> userData = new HashMap<>();
                    userData.put("name", name);
                    userData.put("photoUrl", photoUrl);
                    userData.put("role", "Listener"); // Default
                    userData.put("instrument", "Yok");

                    // Fetch Top Artists
                    fetchTopArtists(authHeader, firebaseUserId, userData, callback);
                } else {
                    callback.onError("Failed to fetch profile");
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    private void fetchTopArtists(String authHeader, String firebaseUserId, Map<String, Object> userData, SyncCallback callback) {
        RetrofitClient.getSpotifyApi().getTopArtists(authHeader, 20).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                List<String> topArtists = new ArrayList<>();
                Map<String, Integer> genreFrequency = new HashMap<>();
                if (response.isSuccessful() && response.body() != null) {
                    JsonArray items = response.body().getAsJsonArray("items");
                    for (int i = 0; i < items.size(); i++) {
                        JsonObject artist = items.get(i).getAsJsonObject();
                        topArtists.add(artist.get("name").getAsString());
                        if (artist.has("genres")) {
                            JsonArray genres = artist.getAsJsonArray("genres");
                            for (int g = 0; g < genres.size(); g++) {
                                String genre = genres.get(g).getAsString();
                                genreFrequency.merge(genre, 1, Integer::sum);
                            }
                        }
                    }
                }
                userData.put("topArtists", topArtists);
                userData.put("topGenres", rankTopGenres(genreFrequency));

                // Fetch Top Tracks
                fetchTopTracks(authHeader, firebaseUserId, userData, callback);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                userData.put("topArtists", new ArrayList<>());
                userData.put("topGenres", new ArrayList<>());
                fetchTopTracks(authHeader, firebaseUserId, userData, callback);
            }
        });
    }

    /** Most-frequent genres first, so the strongest genre signal survives the {@link #MAX_TOP_GENRES} cap. */
    private static List<String> rankTopGenres(Map<String, Integer> genreFrequency) {
        List<String> genres = new ArrayList<>(genreFrequency.keySet());
        genres.sort((a, b) -> genreFrequency.get(b) - genreFrequency.get(a));
        return genres.size() > MAX_TOP_GENRES ? genres.subList(0, MAX_TOP_GENRES) : genres;
    }

    private void fetchTopTracks(String authHeader, String firebaseUserId, Map<String, Object> userData, SyncCallback callback) {
        RetrofitClient.getSpotifyApi().getTopTracks(authHeader, 20).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                List<String> topTracks = new ArrayList<>();
                if (response.isSuccessful() && response.body() != null) {
                    JsonArray items = response.body().getAsJsonArray("items");
                    for (int i = 0; i < items.size(); i++) {
                        topTracks.add(items.get(i).getAsJsonObject().get("name").getAsString());
                    }
                }
                userData.put("topTracks", topTracks);
                
                // Save all to Firebase
                FirebaseManager.getInstance().getDb().collection("users").document(firebaseUserId)
                        .set(userData, com.google.firebase.firestore.SetOptions.merge())
                        .addOnSuccessListener(aVoid -> callback.onSuccess())
                        .addOnFailureListener(e -> callback.onError(e.getMessage()));
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                userData.put("topTracks", new ArrayList<>());
                FirebaseManager.getInstance().getDb().collection("users").document(firebaseUserId)
                        .set(userData, com.google.firebase.firestore.SetOptions.merge())
                        .addOnSuccessListener(aVoid -> callback.onSuccess())
                        .addOnFailureListener(e -> callback.onError(e.getMessage()));
            }
        });
    }

    public void fetchAndSyncCurrentlyPlaying(String accessToken, String firebaseUserId) {
        String authHeader = "Bearer " + accessToken;
        RetrofitClient.getSpotifyApi().getCurrentlyPlaying(authHeader).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                String playingNow = "";
                String playingUrl = "";
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject body = response.body();
                    if (body.has("item") && !body.get("item").isJsonNull()) {
                        JsonObject item = body.getAsJsonObject("item");
                        playingNow = item.has("name") ? item.get("name").getAsString() : "";
                        if (item.has("artists") && item.getAsJsonArray("artists").size() > 0) {
                            String artist = item.getAsJsonArray("artists").get(0).getAsJsonObject().get("name").getAsString();
                            playingNow = artist + " - " + playingNow;
                        }
                        if (item.has("external_urls")) {
                            JsonObject externalUrls = item.getAsJsonObject("external_urls");
                            if (externalUrls.has("spotify")) {
                                playingUrl = externalUrls.get("spotify").getAsString();
                            }
                        }
                    }
                }
                // Save to Firestore
                Map<String, Object> update = new HashMap<>();
                update.put("currentlyPlaying", playingNow);
                update.put("currentlyPlayingUrl", playingUrl);
                FirebaseManager.getInstance().getDb().collection("users").document(firebaseUserId)
                        .set(update, com.google.firebase.firestore.SetOptions.merge());
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                // Ignore failure for currently playing
            }
        });
    }
}
