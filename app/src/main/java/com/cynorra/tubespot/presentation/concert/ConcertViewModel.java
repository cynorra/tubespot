package com.cynorra.tubespot.presentation.concert;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.cynorra.tubespot.data.remote.TicketmasterApiService;
import com.cynorra.tubespot.domain.model.Concert;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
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

    // IMPORTANT: Replace with a real Ticketmaster API Key
    private static final String API_KEY = "YOUR_API_KEY";
    
    private TicketmasterApiService apiService;

    public ConcertViewModel() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://app.ticketmaster.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(TicketmasterApiService.class);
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
        
        if (API_KEY.equals("YOUR_API_KEY")) {
            loadingLiveData.setValue(false);
            errorLiveData.setValue("Ticketmaster API Anahtarı Eksik!");
            return;
        }

        String targetCountry = isGlobal ? null : countryCode;
        
        Call<JsonObject> call = apiService.getEvents(API_KEY, "Music", targetCountry, 20, "date,asc");
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                loadingLiveData.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    List<Concert> parsedConcerts = parseEvents(response.body());
                    concertsLiveData.setValue(parsedConcerts);
                } else {
                    errorLiveData.setValue("API Hatası: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                loadingLiveData.setValue(false);
                errorLiveData.setValue("Bağlantı hatası: " + t.getMessage());
            }
        });
    }

    private List<Concert> parseEvents(JsonObject jsonObject) {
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
}
