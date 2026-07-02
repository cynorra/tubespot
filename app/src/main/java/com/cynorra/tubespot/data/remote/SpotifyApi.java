package com.cynorra.tubespot.data.remote;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

public interface SpotifyApi {
    
    @GET("v1/me")
    Call<JsonObject> getCurrentUserProfile(
            @Header("Authorization") String token
    );

    @GET("v1/me/top/artists")
    Call<JsonObject> getTopArtists(
            @Header("Authorization") String token,
            @Query("limit") int limit
    );

    @GET("v1/me/top/tracks")
    Call<JsonObject> getTopTracks(
            @Header("Authorization") String token,
            @Query("limit") int limit
    );

    @GET("v1/me/player/currently-playing")
    Call<JsonObject> getCurrentlyPlaying(
            @Header("Authorization") String token
    );
}
