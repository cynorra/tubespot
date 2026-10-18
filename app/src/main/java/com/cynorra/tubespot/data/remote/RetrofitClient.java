package com.cynorra.tubespot.data.remote;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String API_BASE_URL = "https://api.spotify.com/";
    private static final String AUTH_BASE_URL = "https://accounts.spotify.com/";

    private static final String DEEZER_BASE_URL = "https://api.deezer.com/";

    private static volatile DeezerApi deezerApi;
    private static volatile SpotifyApi spotifyApi;
    private static volatile SpotifyAuthApi spotifyAuthApi;

    private RetrofitClient() {
    }

    public static DeezerApi getDeezerApi() {
        if (deezerApi == null) {
            synchronized (RetrofitClient.class) {
                if (deezerApi == null) {
                    deezerApi = new Retrofit.Builder()
                            .baseUrl(DEEZER_BASE_URL)
                            .client(httpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(DeezerApi.class);
                }
            }
        }
        return deezerApi;
    }

    public static SpotifyApi getSpotifyApi() {
        if (spotifyApi == null) {
            synchronized (RetrofitClient.class) {
                if (spotifyApi == null) {
                    spotifyApi = new Retrofit.Builder()
                            .baseUrl(API_BASE_URL)
                            .client(httpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(SpotifyApi.class);
                }
            }
        }
        return spotifyApi;
    }

    public static SpotifyAuthApi getSpotifyAuthApi() {
        if (spotifyAuthApi == null) {
            synchronized (RetrofitClient.class) {
                if (spotifyAuthApi == null) {
                    spotifyAuthApi = new Retrofit.Builder()
                            .baseUrl(AUTH_BASE_URL)
                            .client(httpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(SpotifyAuthApi.class);
                }
            }
        }
        return spotifyAuthApi;
    }

    private static OkHttpClient httpClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BASIC);
        return new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build();
    }
}
