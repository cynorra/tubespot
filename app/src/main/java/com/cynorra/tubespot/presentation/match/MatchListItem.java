package com.cynorra.tubespot.presentation.match;

import com.cynorra.tubespot.domain.model.Match;

/** A row in the Match screen: either a section header or a match card. */
public class MatchListItem {

    public enum Type { HEADER, MATCH }

    private final Type type;
    private final String headerTitle;
    private final Match match;

    private MatchListItem(Type type, String headerTitle, Match match) {
        this.type = type;
        this.headerTitle = headerTitle;
        this.match = match;
    }

    public static MatchListItem header(String title) {
        return new MatchListItem(Type.HEADER, title, null);
    }

    public static MatchListItem match(Match match) {
        return new MatchListItem(Type.MATCH, null, match);
    }

    public Type getType() {
        return type;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public Match getMatch() {
        return match;
    }
}
