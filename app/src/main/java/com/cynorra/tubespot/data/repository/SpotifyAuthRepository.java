package com.cynorra.tubespot.data.repository;

import android.content.Context;

import com.cynorra.tubespot.R;
import com.cynorra.tubespot.data.local.TokenStore;
import com.cynorra.tubespot.data.remote.RetrofitClient;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Owns the Spotify Authorization Code + PKCE token lifecycle: code-for-token exchange,
 * refresh, and validity checks. Callers should go through {@link #ensureValidAccessToken}
 * before hitting {@link com.cynorra.tubespot.data.remote.SpotifyApi}.
 */
public class SpotifyAuthRepository {

    public interface TokenCallback {
        void onSuccess(String accessToken);

        void onError(String message);
    }

    public void exchangeCodeForTokens(Context context, String code, String codeVerifier,
                                       String redirectUri, String clientId, TokenCallback callback) {
        RetrofitClient.getSpotifyAuthApi()
                .exchangeCode("authorization_code", code, redirectUri, clientId, codeVerifier)
                .enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        handleTokenResponse(context, response, callback);
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        callback.onError(t.getMessage());
                    }
                });
    }

    public void refreshAccessToken(Context context, String clientId, TokenCallback callback) {
        String refreshToken = TokenStore.getInstance(context).getRefreshToken();
        if (refreshToken == null) {
            callback.onError(context.getString(R.string.error_refresh_token_missing));
            return;
        }
        RetrofitClient.getSpotifyAuthApi()
                .refreshToken("refresh_token", refreshToken, clientId)
                .enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        handleTokenResponse(context, response, callback);
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        callback.onError(t.getMessage());
                    }
                });
    }

    /** Returns a valid access token, transparently refreshing it first if it has expired. */
    public void ensureValidAccessToken(Context context, String clientId, TokenCallback callback) {
        TokenStore store = TokenStore.getInstance(context);
        if (store.isAccessTokenValid()) {
            callback.onSuccess(store.getAccessToken());
            return;
        }
        if (!store.hasRefreshToken()) {
            callback.onError(context.getString(R.string.error_session_expired));
            return;
        }
        refreshAccessToken(context, clientId, callback);
    }

    private void handleTokenResponse(Context context, Response<JsonObject> response, TokenCallback callback) {
        if (!response.isSuccessful() || response.body() == null) {
            callback.onError(context.getString(R.string.error_spotify_token_request_failed, response.code()));
            return;
        }
        JsonObject body = response.body();
        if (!body.has("access_token") || body.get("access_token").isJsonNull()) {
            callback.onError(context.getString(R.string.error_spotify_no_access_token));
            return;
        }
        String accessToken = body.get("access_token").getAsString();
        String refreshToken = body.has("refresh_token") && !body.get("refresh_token").isJsonNull()
                ? body.get("refresh_token").getAsString() : null;
        long expiresIn = body.has("expires_in") && !body.get("expires_in").isJsonNull()
                ? body.get("expires_in").getAsLong() : 3600L;

        TokenStore.getInstance(context).saveTokens(accessToken, refreshToken, expiresIn);
        callback.onSuccess(accessToken);
    }
}
