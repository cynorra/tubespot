package com.cynorra.tubespot.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PkceUtilTest {

    @Test
    public void generateCodeVerifier_isUrlSafeAndNonEmpty() {
        String verifier = PkceUtil.generateCodeVerifier();
        assertTrue(verifier.length() >= 43);
        assertTrue(verifier.matches("^[A-Za-z0-9\\-_]+$"));
    }

    @Test
    public void generateCodeVerifier_isRandomPerCall() {
        String first = PkceUtil.generateCodeVerifier();
        String second = PkceUtil.generateCodeVerifier();
        assertTrue(!first.equals(second));
    }

    @Test
    public void generateCodeChallenge_matchesRfc7636AppendixBVector() {
        // Known test vector from RFC 7636 Appendix B.
        String verifier = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk";
        String expectedChallenge = "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM";

        assertEquals(expectedChallenge, PkceUtil.generateCodeChallenge(verifier));
    }
}
