package com.cynorra.tubespot.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ProfanityFilterUtil {

    // Simple keyword filter. In a real world app, this could be fetched from Firebase Remote Config or a Cloud Function.
    private static final Set<String> BAD_WORDS = new HashSet<>(Arrays.asList(
            "amk", "aq", "sg", "sik", "sikerim", "oç", "pic", "piç", "ibne", "orospu", "fuck", "bitch", "shit", "asshole"
    ));

    public static boolean containsProfanity(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }

        String lowerCaseText = text.toLowerCase().replaceAll("[^a-z0-9ğüşöçı\\s]", "");
        String[] words = lowerCaseText.split("\\s+");

        for (String word : words) {
            if (BAD_WORDS.contains(word)) {
                return true;
            }
        }
        return false;
    }
}
