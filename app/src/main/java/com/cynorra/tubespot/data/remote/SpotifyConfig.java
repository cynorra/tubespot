package com.cynorra.tubespot.data.remote;

/**
 * Single source of truth for the Spotify app registration constants used across the
 * Authorization Code + PKCE login flow and token refresh calls.
 */
public final class SpotifyConfig {

    /**
     * Master switch for the Spotify integration. Kept off while Spotify's Extended Quota
     * approval is pending; flip to true to restore login, token refresh and playback sync.
     */
    public static final boolean ENABLED = false;

    public static final String CLIENT_ID = "049362f3e6c04e2ca26af07cd2d6174f";
    public static final String REDIRECT_URI = "tubespot://callback";
    public static final String SCOPES = "user-top-read user-read-currently-playing";

    private SpotifyConfig() {
    }
}
