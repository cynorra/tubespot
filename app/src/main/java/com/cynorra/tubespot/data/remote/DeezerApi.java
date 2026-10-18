package com.cynorra.tubespot.data.remote;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/** Deezer's public catalog search; needs no API key or user authorization. */
public interface DeezerApi {

    @GET("search/artist")
    Call<JsonObject> searchArtists(@Query("q") String query, @Query("limit") int limit);
}
