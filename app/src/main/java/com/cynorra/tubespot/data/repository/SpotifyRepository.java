package com.cynorra.tubespot.data.repository;

import com.cynorra.tubespot.data.remote.FirebaseManager;
import com.cynorra.tubespot.data.remote.RetrofitClient;
import com.cynorra.tubespot.data.remote.SpotifyApi;
import com.google.gson.JsonElement;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SpotifyRepository {
    private final SpotifyApi spotifyApi;
    private final FirebaseManager firebaseManager;

    public SpotifyRepository() {
        spotifyApi = RetrofitClient.getSpotifyApi();
        firebaseManager = FirebaseManager.getInstance();
    }

    public void syncSpotifyDataToFirebase(String accessToken, String userId) {
        String bearerToken = "Bearer " + accessToken;

        spotifyApi.getTopArtists(bearerToken, 20).enqueue(new Callback<JsonElement>() {
            @Override
            public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> data = new HashMap<>();
                    data.put("topArtistsData", response.body().toString()); // Simplified for MVP
                    firebaseManager.saveUserTopData(userId, data);
                }
            }

            @Override
            public void onFailure(Call<JsonElement> call, Throwable t) {
                // Handle failure
            }
        });

        spotifyApi.getTopTracks(bearerToken, 20).enqueue(new Callback<JsonElement>() {
            @Override
            public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> data = new HashMap<>();
                    data.put("topTracksData", response.body().toString()); // Simplified for MVP
                    firebaseManager.saveUserTopData(userId, data);
                }
            }

            @Override
            public void onFailure(Call<JsonElement> call, Throwable t) {
                // Handle failure
            }
        });
    }
}
