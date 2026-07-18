package com.cynorra.tubespot.data.local;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TokenStoreExpiryTest {

    @Test
    public void wellBeforeExpiry_isNotExpired() {
        long now = 1_000_000L;
        long expiresAt = now + TokenStore.EXPIRY_SAFETY_MARGIN_MS + 60_000L;
        assertFalse(TokenStore.isExpired(expiresAt, now));
    }

    @Test
    public void withinSafetyMargin_isTreatedAsExpired() {
        long now = 1_000_000L;
        long expiresAt = now + TokenStore.EXPIRY_SAFETY_MARGIN_MS - 1L;
        assertTrue(TokenStore.isExpired(expiresAt, now));
    }

    @Test
    public void pastExpiry_isExpired() {
        long now = 1_000_000L;
        long expiresAt = now - 1L;
        assertTrue(TokenStore.isExpired(expiresAt, now));
    }
}
