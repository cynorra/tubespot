package com.cynorra.tubespot.data.remote;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

/**
 * https://accounts.spotify.com/api/token — Authorization Code + PKCE token exchange and refresh.
 */
public interface SpotifyAuthApi {

    @FormUrlEncoded
    @POST("api/token")
    Call<JsonObject> exchangeCode(
            @Field("grant_type") String grantType,
            @Field("code") String code,
            @Field("redirect_uri") String redirectUri,
            @Field("client_id") String clientId,
            @Field("code_verifier") String codeVerifier
    );

    @FormUrlEncoded
    @POST("api/token")
    Call<JsonObject> refreshToken(
            @Field("grant_type") String grantType,
            @Field("refresh_token") String refreshToken,
            @Field("client_id") String clientId
    );
}
