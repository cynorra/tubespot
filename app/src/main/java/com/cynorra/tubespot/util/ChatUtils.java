package com.cynorra.tubespot.util;

public class ChatUtils {

    private ChatUtils() {
    }

    /**
     * Deterministic chat id for a 1:1 conversation between two users, independent of
     * who opens it first. Avoids having to persist a separate "match" document.
     */
    public static String buildChatId(String userIdA, String userIdB) {
        if (userIdA == null || userIdB == null) {
            throw new IllegalArgumentException("User ids must not be null");
        }
        return userIdA.compareTo(userIdB) <= 0
                ? userIdA + "_" + userIdB
                : userIdB + "_" + userIdA;
    }
}
