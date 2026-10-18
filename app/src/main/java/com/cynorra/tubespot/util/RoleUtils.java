package com.cynorra.tubespot.util;

import android.content.Context;
import com.cynorra.tubespot.R;

public class RoleUtils {
    public static String getLocalizedRole(Context context, String rawRole) {
        if (rawRole == null || rawRole.isEmpty()) return context.getString(R.string.role_listener);
        
        switch (rawRole.toLowerCase(java.util.Locale.ROOT)) {
            case "listener":
                return context.getString(R.string.role_listener);
            case "musician":
                return context.getString(R.string.role_musician);
            case "ai_artist":
                return "AI Artist"; // Add to strings.xml if needed
            default:
                return rawRole;
        }
    }

    public static String getLocalizedInstrument(Context context, String rawInstrument) {
        if (rawInstrument == null || rawInstrument.isEmpty() || rawInstrument.equalsIgnoreCase("none") || rawInstrument.equalsIgnoreCase("yok")) {
            return context.getString(R.string.no_instrument);
        }
        return rawInstrument;
    }
}
