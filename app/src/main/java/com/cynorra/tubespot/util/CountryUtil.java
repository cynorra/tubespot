package com.cynorra.tubespot.util;

import android.content.Context;
import android.telephony.TelephonyManager;

import java.util.Locale;

/**
 * Resolves the user's country as an upper-case ISO 3166-1 alpha-2 code. The SIM/network country
 * is preferred over the device locale, because a phone set to Turkish while living in the UK
 * would otherwise be treated as a Turkish user (wrong concerts, wrong match pool).
 */
public final class CountryUtil {

    private CountryUtil() {
    }

    /** Returns the detected country code, or an empty string when nothing reliable is available. */
    public static String getCountryCode(Context context) {
        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (tm != null) {
            String sim = tm.getSimCountryIso();
            if (sim != null && sim.length() == 2) {
                return sim.toUpperCase(Locale.ROOT);
            }
            String network = tm.getNetworkCountryIso();
            if (network != null && network.length() == 2) {
                return network.toUpperCase(Locale.ROOT);
            }
        }
        String locale = Locale.getDefault().getCountry();
        return locale != null ? locale.toUpperCase(Locale.ROOT) : "";
    }
}
