package com.cynorra.tubespot.data.remote;

import com.cynorra.tubespot.domain.model.DeezerTrack;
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

/**
 * Zero-key Deezer public catalog helper: fetches live Global Trending tracks & track search
 * with playable 30-second MP3 preview URLs and album artwork.
 */
public final class DeezerCatalogService {

    public interface TracksCallback {
        void onResult(List<DeezerTrack> tracks);
    }

    private static volatile DeezerApi api;
    private static List<DeezerTrack> cachedTrending = Collections.emptyList();
    private static long cachedAtMs = 0L;
    private static final long CACHE_TTL_MS = 10 * 60 * 1000L;

    private DeezerCatalogService() {}

    private static DeezerApi getApi() {
        if (api == null) {
            synchronized (DeezerCatalogService.class) {
                if (api == null) {
                    api = new Retrofit.Builder()
                            .baseUrl("https://api.deezer.com/")
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(DeezerApi.class);
                }
            }
        }
        return api;
    }

    public static void fetchTrending(int limit, TracksCallback cb) {
        if (!cachedTrending.isEmpty() && (System.currentTimeMillis() - cachedAtMs) < CACHE_TTL_MS) {
            cb.onResult(new ArrayList<>(cachedTrending));
            return;
        }
        getApi().getChartTracks(limit).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                List<DeezerTrack> tracks = parseTracks(response.isSuccessful() ? response.body() : null);
                if (!tracks.isEmpty()) {
                    cachedTrending = tracks;
                    cachedAtMs = System.currentTimeMillis();
                }
                cb.onResult(tracks);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                cb.onResult(cachedTrending.isEmpty() ? Collections.emptyList() : new ArrayList<>(cachedTrending));
            }
        });
    }

    public static void searchTracks(String query, int limit, TracksCallback cb) {
        if (query == null || query.trim().isEmpty()) {
            cb.onResult(Collections.emptyList());
            return;
        }
        getApi().searchTracks(query.trim(), limit).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                cb.onResult(parseTracks(response.isSuccessful() ? response.body() : null));
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                cb.onResult(Collections.emptyList());
            }
        });
    }

    private static List<DeezerTrack> parseTracks(JsonObject body) {
        List<DeezerTrack> out = new ArrayList<>();
        if (body == null || !body.has("data") || !body.get("data").isJsonArray()) return out;
        JsonArray arr = body.getAsJsonArray("data");
        for (JsonElement el : arr) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            String preview = optStr(o, "preview");
            if (preview.isEmpty()) continue; // only playable tracks
            String id = optStr(o, "id");
            String title = optStr(o, "title_short");
            if (title.isEmpty()) title = optStr(o, "title");
            String artist = "";
            if (o.has("artist") && o.get("artist").isJsonObject()) {
                artist = optStr(o.getAsJsonObject("artist"), "name");
            }
            String cover = "";
            if (o.has("album") && o.get("album").isJsonObject()) {
                JsonObject alb = o.getAsJsonObject("album");
                cover = optStr(alb, "cover_medium");
                if (cover.isEmpty()) cover = optStr(alb, "cover");
            }
            String link = optStr(o, "link");
            out.add(new DeezerTrack(id, title, artist, cover, preview, link));
        }
        return out;
    }

    private static String optStr(JsonObject o, String key) {
        if (o == null || !o.has(key) || o.get(key).isJsonNull()) return "";
        try {
            return o.get(key).getAsString();
        } catch (Exception e) {
            return "";
        }
    }
}
