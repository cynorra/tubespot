package com.cynorra.tubespot.util;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Spotify link helpers that only use what Spotify permits without user auth:
 * plain open.spotify.com links and the public oEmbed endpoint (title + thumbnail).
 * No scraping, no private API, no playlist modification.
 */
public final class SpotifyLinkUtil {

    private static final Pattern WEB = Pattern.compile(
            "^https?://open\\.spotify\\.com/(?:intl-[a-z]{2,5}/)?(playlist|track|album)/([A-Za-z0-9]{22})(?:[/?#].*)?$");
    private static final Pattern URI = Pattern.compile("^spotify:(playlist|track|album):([A-Za-z0-9]{22})$");

    public static final class Parsed {
        public final String type; // playlist | track | album
        public final String id;
        public final String url;  // canonical https link

        Parsed(String type, String id) {
            this.type = type;
            this.id = id;
            this.url = "https://open.spotify.com/" + type + "/" + id;
        }
    }

    public static final class Meta {
        public String title;
        public String thumbnailUrl;
    }

    private SpotifyLinkUtil() {}

    /** Returns null if the input is not a Spotify playlist/track/album link or URI. */
    public static Parsed parse(String input) {
        if (input == null) return null;
        String s = input.trim();
        Matcher m = WEB.matcher(s);
        if (!m.matches()) m = URI.matcher(s);
        return m.matches() ? new Parsed(m.group(1), m.group(2)) : null;
    }

    /** Blocking call, run off the main thread. Returns null on any failure. */
    public static Meta fetchOEmbed(String canonicalUrl) {
        HttpURLConnection c = null;
        try {
            URL u = new URL("https://open.spotify.com/oembed?url=" + URLEncoder.encode(canonicalUrl, "UTF-8"));
            c = (HttpURLConnection) u.openConnection();
            c.setConnectTimeout(6000);
            c.setReadTimeout(6000);
            if (c.getResponseCode() != 200) return null;
            StringBuilder sb = new StringBuilder();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
            }
            JSONObject j = new JSONObject(sb.toString());
            Meta meta = new Meta();
            meta.title = j.optString("title", "");
            meta.thumbnailUrl = j.optString("thumbnail_url", "");
            return meta;
        } catch (Exception e) {
            return null;
        } finally {
            if (c != null) c.disconnect();
        }
    }
}
