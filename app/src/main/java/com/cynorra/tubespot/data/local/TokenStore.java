package com.cynorra.tubespot.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * Encrypted storage for the Spotify access/refresh tokens and the transient
 * PKCE code_verifier/state pair used while a login is in flight.
 */
public class TokenStore {

    private static final String PREFS_NAME = "spotify_secure_prefs";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_EXPIRES_AT = "expires_at";
    private static final String KEY_PENDING_CODE_VERIFIER = "pending_code_verifier";
    private static final String KEY_PENDING_STATE = "pending_state";

    /** Treat a token as expired this many ms before its real expiry, to absorb request latency. */
    static final long EXPIRY_SAFETY_MARGIN_MS = 60_000L;

    private static volatile TokenStore instance;

    private final SharedPreferences prefs;

    private TokenStore(Context context) {
        prefs = createEncryptedPrefs(context.getApplicationContext());
    }

    public static TokenStore getInstance(Context context) {
        if (instance == null) {
            synchronized (TokenStore.class) {
                if (instance == null) {
                    instance = new TokenStore(context);
                }
            }
        }
        return instance;
    }

    private static SharedPreferences createEncryptedPrefs(Context context) {
        try {
            return buildEncryptedPrefs(context);
        } catch (GeneralSecurityException | IOException e) {
            // The prefs file exists but can't be decrypted with the current Keystore master
            // key (e.g. leftover state, or somehow restored from another device despite the
            // backup exclusion). Wipe it and start fresh instead of crashing the whole app —
            // worst case the user has to log in again.
            context.deleteSharedPreferences(PREFS_NAME);
            try {
                return buildEncryptedPrefs(context);
            } catch (GeneralSecurityException | IOException retryFailure) {
                throw new IllegalStateException("Unable to create encrypted token store", retryFailure);
            }
        }
    }

    private static SharedPreferences buildEncryptedPrefs(Context context) throws GeneralSecurityException, IOException {
        MasterKey masterKey = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();
        return EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public synchronized void saveTokens(String accessToken, String refreshToken, long expiresInSeconds) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_ACCESS_TOKEN, accessToken);
        if (refreshToken != null) {
            editor.putString(KEY_REFRESH_TOKEN, refreshToken);
        }
        editor.putLong(KEY_EXPIRES_AT, System.currentTimeMillis() + expiresInSeconds * 1000L);
        editor.apply();
    }

    public synchronized String getAccessToken() {
        return prefs.getString(KEY_ACCESS_TOKEN, null);
    }

    public synchronized String getRefreshToken() {
        return prefs.getString(KEY_REFRESH_TOKEN, null);
    }

    public synchronized boolean hasRefreshToken() {
        return getRefreshToken() != null;
    }

    public synchronized boolean isAccessTokenValid() {
        String token = getAccessToken();
        long expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L);
        return token != null && !isExpired(expiresAt, System.currentTimeMillis());
    }

    /** Pure expiry check, kept free of Android/SharedPreferences so it is unit-testable on the JVM. */
    public static boolean isExpired(long expiresAtEpochMillis, long nowEpochMillis) {
        return nowEpochMillis >= expiresAtEpochMillis - EXPIRY_SAFETY_MARGIN_MS;
    }

    public synchronized void savePendingCodeVerifier(String codeVerifier) {
        prefs.edit().putString(KEY_PENDING_CODE_VERIFIER, codeVerifier).apply();
    }

    public synchronized String consumePendingCodeVerifier() {
        String verifier = prefs.getString(KEY_PENDING_CODE_VERIFIER, null);
        prefs.edit().remove(KEY_PENDING_CODE_VERIFIER).apply();
        return verifier;
    }

    public synchronized void savePendingState(String state) {
        prefs.edit().putString(KEY_PENDING_STATE, state).apply();
    }

    public synchronized String consumePendingState() {
        String state = prefs.getString(KEY_PENDING_STATE, null);
        prefs.edit().remove(KEY_PENDING_STATE).apply();
        return state;
    }

    public synchronized void clear() {
        prefs.edit().clear().apply();
    }
}
