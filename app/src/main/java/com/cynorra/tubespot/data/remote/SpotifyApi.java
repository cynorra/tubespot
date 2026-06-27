package com.cynorra.tubespot.data.remote;

import com.google.gson.JsonElement;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

public interface SpotifyApi {
    @GET("v1/me/top/artists")
    Call<JsonElement> getTopArtists(
            @Header("Authorization") String token,
            @Query("limit") int limit
    );

    @GET("v1/me/top/tracks")
    Call<JsonElement> getTopTracks(
            @Header("Authorization") String token,
            @Query("limit") int limit
    );
}
