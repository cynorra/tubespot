package com.cynorra.tubespot.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public class ProfanityFilterUtil {

    public static class ValidationResult {
        private final boolean valid;
        private final int errorResId;
        private final String fallbackErrorMessage;

        public ValidationResult(boolean valid, int errorResId) {
            this.valid = valid;
            this.errorResId = errorResId;
            this.fallbackErrorMessage = null;
        }

        public ValidationResult(boolean valid, String fallbackErrorMessage) {
            this.valid = valid;
            this.errorResId = 0;
            this.fallbackErrorMessage = fallbackErrorMessage;
        }

        public boolean isValid() {
            return valid;
        }

        public String getLocalizedErrorMessage(android.content.Context context) {
            if (errorResId != 0 && context != null) {
                return context.getString(errorResId);
            }
            return fallbackErrorMessage != null ? fallbackErrorMessage : "";
        }

        public String getErrorMessage() {
            return fallbackErrorMessage != null ? fallbackErrorMessage : "";
        }
    }

    // 1. Multi-Lingual Profanity, Swear & Slang Dictionary (TR, EN, DE, ES, FR, IT, RU, PT)
    private static final Set<String> PROFANITY_WORDS = new HashSet<>(Arrays.asList(
            // Turkish (TR)
            "amk", "aq", "sg", "sik", "sikerim", "sikim", "sikti", "siktir", "sikiş", "oç", "oc", "pic", "piç",
            "ibne", "orospu", "orospucocugu", "yarrak", "yarak", "göt", "got", "götten", "puşt", "kancık",
            "yarram", "amcık", "amcik", "dalyarak", "kahpe", "yavşak", "yavsak", "taşak", "tasak", "sikko",

            // English (EN)
            "fuck", "fucker", "fucking", "bitch", "shit", "asshole", "cunt", "bastard", "dick", "pussy",
            "nigger", "slut", "whore", "prick", "motherfucker", "wanker", "twat", "cock", "fag", "faggot",

            // German (DE)
            "scheisse", "scheisse", "arschloch", "hurensohn", "fotze", "wichser", "miststueck", "schlampe", "drecksack",

            // Spanish (ES)
            "mierda", "puto", "puta", "cabron", "pendejo", "maricon", "gilipollas", "chinga", "chingada", "joder",

            // French (FR)
            "merde", "putain", "salope", "encule", "connard", "conne", "filsdepute", "baiser",

            // Italian (IT)
            "stronzo", "stronzetto", "cazzo", "puttana", "minchia", "vaffanculo", "coglione",

            // Russian (RU transliterated)
            "blyat", "blyad", "suka", "pizdec", "khuy", "ebal", "pidor", "mudak",

            // Portuguese (PT)
            "porra", "caralho", "foda", "arrombado", "corno"
    ));

    // 2. Multi-Lingual +18 / Adult / Explicit Content Keywords
    private static final Set<String> ADULT_KEYWORDS = new HashSet<>(Arrays.asList(
            "+18", "escort", "eskort", "porno", "porn", "sex", "seks", "nude", "onlyfans", "nsfw",
            "sekstalebi", "anal", "oral", "swinger", "skort", "vipescort", "jigolo", "grupseks",
            "t.me/+18", "t.me/escort", "wa.me/+18", "sexparti", "sexstory", "cinsellik", "erotic",
            "erotik", "hentai", "camgirl", "sugardaddy", "sugardaddy", "striptease", "webcam18"
    ));

    // 3. Multi-Lingual Gambling / Spam URLs / Telegram & WhatsApp & Crypto Invites
    private static final Set<String> SPAM_KEYWORDS = new HashSet<>(Arrays.asList(
            "t.me/", "wa.me/", "chat.whatsapp.com", "bit.ly/", "tinyurl.com/", "goo.gl/", "discord.gg/",
            "telegram.me/", "bahis", "bet90", "bets10", "casino", "slot", "denemebonusu", "sweetbonanza",
            "bwin", "bet365", "parakazan", "kriptokazan", "t.me/joinchat", "crypto", "bitcoin", "airdrop",
            "invest", "earnmoney", "fastmoney", "betting"
    ));

    // Multi-national phone number pattern (matches TR 05xx, +90, +1, +44, +49, +33, +34, +7 etc.)
    private static final Pattern PHONE_PATTERN = Pattern.compile("(?:\\+?\\d{1,3}[-.\\s]?)?\\(?\\d{3}\\)?[-.\\s]?\\d{3}[-.\\s]?\\d{4,6}");

    // Character repetition pattern for flooding (e.g. "aaaaaa", "kkkkkk")
    private static final Pattern REPEATED_CHARS_PATTERN = Pattern.compile("(.)\\1{4,}");

    public static boolean containsProfanity(String text) {
        return !validateContent(text).isValid();
    }

    public static ValidationResult validateContent(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new ValidationResult(false, com.cynorra.tubespot.R.string.val_empty_content);
        }

        String trimmed = text.trim();

        if (trimmed.length() < 3) {
            return new ValidationResult(false, com.cynorra.tubespot.R.string.val_min_length);
        }

        if (trimmed.length() > 500) {
            return new ValidationResult(false, com.cynorra.tubespot.R.string.val_max_length);
        }

        // Check for character flooding (e.g. "aaaaaaa", "kkkkkkk")
        if (REPEATED_CHARS_PATTERN.matcher(trimmed).find()) {
            return new ValidationResult(false, com.cynorra.tubespot.R.string.val_char_flooding);
        }

        // Check for ALL CAPS shouting (longer than 15 chars)
        if (trimmed.length() >= 15 && trimmed.equals(trimmed.toUpperCase(java.util.Locale.getDefault())) && Pattern.compile("[A-ZĞÜŞİÖÇÄÖÜÁÉÍÓÚ]").matcher(trimmed).find()) {
            return new ValidationResult(false, com.cynorra.tubespot.R.string.val_all_caps);
        }

        // Check for phone number spam
        if (PHONE_PATTERN.matcher(trimmed).find()) {
            return new ValidationResult(false, com.cynorra.tubespot.R.string.val_phone_number);
        }

        // Normalize text: replace leetspeak digits/symbols, clear obfuscation spaces
        String normalized = normalizeText(trimmed);

        // Check for +18 / Adult content
        for (String adultKeyword : ADULT_KEYWORDS) {
            if (normalized.contains(adultKeyword)) {
                return new ValidationResult(false, com.cynorra.tubespot.R.string.val_adult_content);
            }
        }

        // Check for Spam / Betting / Telegram links
        for (String spamKeyword : SPAM_KEYWORDS) {
            if (normalized.contains(spamKeyword)) {
                return new ValidationResult(false, com.cynorra.tubespot.R.string.val_spam_link);
            }
        }

        // Check for Profanity / Slang
        String[] words = normalized.split("\\s+");
        for (String word : words) {
            if (PROFANITY_WORDS.contains(word)) {
                return new ValidationResult(false, com.cynorra.tubespot.R.string.val_profanity);
            }
        }

        // Also check obfuscated single-word concatenated match
        String noSpaceNormalized = normalized.replaceAll("\\s+", "");
        for (String badWord : PROFANITY_WORDS) {
            if (badWord.length() >= 4 && noSpaceNormalized.contains(badWord)) {
                return new ValidationResult(false, com.cynorra.tubespot.R.string.val_profanity);
            }
        }

        // Check word count repeat flooding (e.g., "test test test test test")
        if (words.length >= 5) {
            int maxCount = 0;
            for (String w1 : words) {
                int count = 0;
                for (String w2 : words) {
                    if (w1.equals(w2)) count++;
                }
                if (count > maxCount) maxCount = count;
            }
            if (maxCount >= 5 && maxCount > words.length / 2) {
                return new ValidationResult(false, com.cynorra.tubespot.R.string.val_word_repeat);
            }
        }

        return new ValidationResult(true, 0);
    }

    private static String normalizeText(String input) {
        if (input == null) return "";
        String s = input.toLowerCase(java.util.Locale.getDefault());

        // Leetspeak replacements
        s = s.replace('@', 'a')
             .replace('0', 'o')
             .replace('1', 'i')
             .replace('!', 'i')
             .replace('3', 'e')
             .replace('$', 's')
             .replace('7', 't')
             .replace('v', 'u');

        // Multi-lingual character normalization for matching
        s = s.replace('ı', 'i')
             .replace('ğ', 'g')
             .replace('ü', 'u')
             .replace('ş', 's')
             .replace('ö', 'o')
             .replace('ç', 'c')
             .replace('ä', 'a')
             .replace('ß', 's')
             .replace('é', 'e')
             .replace('è', 'e')
             .replace('à', 'a')
             .replace('á', 'a')
             .replace('ñ', 'n');

        // Remove non-alphanumeric chars except space and slash (for url pattern)
        s = s.replaceAll("[^a-z0-9\\s/.]", "");

        return s;
    }
}
