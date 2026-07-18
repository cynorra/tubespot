package com.cynorra.tubespot.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * RFC 7636 PKCE helpers for the Spotify Authorization Code flow.
 */
public class PkceUtil {

    private static final int VERIFIER_BYTE_LENGTH = 64;

    private PkceUtil() {
    }

    public static String generateCodeVerifier() {
        byte[] bytes = new byte[VERIFIER_BYTE_LENGTH];
        new SecureRandom().nextBytes(bytes);
        return base64UrlEncode(bytes);
    }

    public static String generateCodeChallenge(String codeVerifier) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));
            return base64UrlEncode(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private static String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
