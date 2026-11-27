package com.cynorra.tubespot.data.remote;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/** Deezer's public catalog & charts API; needs no API key or OAuth and returns 30s MP3 previews. */
public interface DeezerApi {

    @GET("search/artist")
    Call<JsonObject> searchArtists(@Query("q") String query, @Query("limit") int limit);

    @GET("search/track")
    Call<JsonObject> searchTracks(@Query("q") String query, @Query("limit") int limit);

    @GET("chart/0/tracks")
    Call<JsonObject> getChartTracks(@Query("limit") int limit);
}
