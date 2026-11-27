package com.cynorra.tubespot.presentation.concert;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.cynorra.tubespot.data.remote.SeatGeekApiService;
import com.cynorra.tubespot.data.remote.TicketmasterApiService;
import com.cynorra.tubespot.data.repository.FirebaseRepository;
import com.cynorra.tubespot.domain.model.Concert;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ConcertViewModel extends ViewModel {
    private final MutableLiveData<List<Concert>> concertsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    // IMPORTANT: Replace with real API Keys
    private static final String TM_API_KEY = "RqnRahCKp0wHsit0yWGv9pCWSTgjy8YE";
    private static final String SG_CLIENT_ID = "YOUR_SG_CLIENT_ID";
    
    private TicketmasterApiService tmApiService;
    private SeatGeekApiService sgApiService;
    private FirebaseRepository firebaseRepository;

    public ConcertViewModel() {
        firebaseRepository = new FirebaseRepository();
        Retrofit tmRetrofit = new Retrofit.Builder()
                .baseUrl("https://app.ticketmaster.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        tmApiService = tmRetrofit.create(TicketmasterApiService.class);

        Retrofit sgRetrofit = new Retrofit.Builder()
                .baseUrl("https://api.seatgeek.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        sgApiService = sgRetrofit.create(SeatGeekApiService.class);
    }

    public LiveData<List<Concert>> getConcertsLiveData() {
        return concertsLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void loadConcerts(boolean isGlobal, String countryCode) {
        loadingLiveData.setValue(true);
        
        boolean hasTmKey = !TM_API_KEY.isEmpty() && !"YOUR_TM_API_KEY".equals(TM_API_KEY);
        boolean hasSgKey = !SG_CLIENT_ID.isEmpty() && !"YOUR_SG_CLIENT_ID".equals(SG_CLIENT_ID);

        if (!hasTmKey && !hasSgKey) {
            loadConcertsFromFirebase();
            return;
        }

        String tmCountry = isGlobal ? null : countryCode;
        String sgCountry = isGlobal ? null : countryCode;
        
        final List<Concert> combinedResults = new ArrayList<>();
        final int expectedRequests = (hasTmKey ? 1 : 0) + (hasSgKey ? 1 : 0);
        final int[] completedRequests = {0};
        
        Runnable checkCompletion = () -> {
            completedRequests[0]++;
            if (completedRequests[0] >= expectedRequests) {
                if (!combinedResults.isEmpty()) {
                    loadingLiveData.setValue(false);
                    Collections.shuffle(combinedResults);
                    concertsLiveData.setValue(combinedResults);
                } else if (!isGlobal && hasTmKey) {
                    // Auto-fallback to global concerts if local country has 0 Ticketmaster events
                    loadConcerts(true, countryCode);
                } else {
                    loadConcertsFromFirebase();
                }
            }
        };

        // 1. Ticketmaster İsteği
        if (hasTmKey) {
            tmApiService.getEvents(TM_API_KEY, "Music", tmCountry, 20, "date,asc").enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        combinedResults.addAll(parseTmEvents(response.body()));
                    }
                    checkCompletion.run();
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    checkCompletion.run();
                }
            });
        }

        // 2. SeatGeek İsteği
        if (hasSgKey) {
            sgApiService.getEvents(SG_CLIENT_ID, "concert", sgCountry, 20, "datetime_utc.asc").enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        combinedResults.addAll(parseSgEvents(response.body()));
                    }
                    checkCompletion.run();
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    checkCompletion.run();
                }
            });
        }
    }

    private List<Concert> parseTmEvents(JsonObject jsonObject) {
        List<Concert> list = new ArrayList<>();
        try {
            if (jsonObject.has("_embedded")) {
                JsonObject embedded = jsonObject.getAsJsonObject("_embedded");
                if (embedded.has("events")) {
                    JsonArray events = embedded.getAsJsonArray("events");
                    for (int i = 0; i < events.size(); i++) {
                        JsonObject event = events.get(i).getAsJsonObject();
                        String id = event.has("id") ? event.get("id").getAsString() : "";
                        String name = event.has("name") ? event.get("name").getAsString() : "";
                        
                        String date = "";
                        if (event.has("dates")) {
                            JsonObject dates = event.getAsJsonObject("dates");
                            if (dates.has("start")) {
                                JsonObject start = dates.getAsJsonObject("start");
                                date = start.has("localDate") ? start.get("localDate").getAsString() : "";
                            }
                        }
                        
                        String imageUrl = "";
                        if (event.has("images")) {
                            JsonArray images = event.getAsJsonArray("images");
                            if (images.size() > 0) {
                                imageUrl = images.get(0).getAsJsonObject().get("url").getAsString();
                            }
                        }
                        
                        String venueName = "";
                        if (event.has("_embedded")) {
                            JsonObject eventEmbedded = event.getAsJsonObject("_embedded");
                            if (eventEmbedded.has("venues")) {
                                JsonArray venues = eventEmbedded.getAsJsonArray("venues");
                                if (venues.size() > 0) {
                                    JsonObject venue = venues.get(0).getAsJsonObject();
                                    venueName = venue.has("name") ? venue.get("name").getAsString() : "";
                                }
                            }
                        }
                        
                        list.add(new Concert(id, name, "", venueName, date, imageUrl));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private List<Concert> parseSgEvents(JsonObject jsonObject) {
        List<Concert> list = new ArrayList<>();
        try {
            if (jsonObject.has("events")) {
                JsonArray events = jsonObject.getAsJsonArray("events");
                for (int i = 0; i < events.size(); i++) {
                    JsonObject event = events.get(i).getAsJsonObject();
                    String id = event.has("id") ? event.get("id").getAsString() : "";
                    String name = event.has("title") ? event.get("title").getAsString() : "";
                    String date = event.has("datetime_local") ? event.get("datetime_local").getAsString() : "";
                    
                    String venueName = "";
                    if (event.has("venue")) {
                        JsonObject venue = event.getAsJsonObject("venue");
                        venueName = venue.has("name") ? venue.get("name").getAsString() : "";
                    }
                    
                    String imageUrl = "";
                    if (event.has("performers")) {
                        JsonArray performers = event.getAsJsonArray("performers");
                        if (performers.size() > 0) {
                            JsonObject performer = performers.get(0).getAsJsonObject();
                            if (performer.has("image") && !performer.get("image").isJsonNull()) {
                                imageUrl = performer.get("image").getAsString();
                            }
                        }
                    }
                    list.add(new Concert(id, name, "", venueName, date, imageUrl));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private void loadConcertsFromFirebase() {
        firebaseRepository.fetchConcerts(
            concerts -> {
                loadingLiveData.setValue(false);
                concertsLiveData.setValue(concerts);
            },
            e -> {
                loadingLiveData.setValue(false);
                errorLiveData.setValue("load_error");
            }
        );
    }
}
