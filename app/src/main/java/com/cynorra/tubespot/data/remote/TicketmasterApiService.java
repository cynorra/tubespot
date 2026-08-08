package com.cynorra.tubespot.data.remote;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TicketmasterApiService {
    // API endpoint for event search
    @GET("discovery/v2/events.json")
    Call<JsonObject> getEvents(
            @Query("apikey") String apiKey,
            @Query("classificationName") String classificationName,
            @Query("countryCode") String countryCode,
            @Query("size") int size,
            @Query("sort") String sort
    );
}
