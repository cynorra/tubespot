package com.cynorra.tubespot.data.remote;

import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface SeatGeekApiService {
    // API endpoint for event search
    @GET("2/events")
    Call<JsonObject> getEvents(
            @Query("client_id") String clientId,
            @Query("taxonomies.name") String taxonomyName,
            @Query("venue.country") String countryCode,
            @Query("per_page") int perPage,
            @Query("sort") String sort
    );
}
