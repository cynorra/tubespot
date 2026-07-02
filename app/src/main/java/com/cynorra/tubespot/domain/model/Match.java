package com.cynorra.tubespot.domain.model;

import java.util.List;

public class Match {
    private String matchId;
    private User otherUser;
    private int matchScorePercentage;
    private String lastMessage;

    public Match(String matchId, User otherUser, int matchScorePercentage, String lastMessage) {
        this.matchId = matchId;
        this.otherUser = otherUser;
        this.matchScorePercentage = matchScorePercentage;
        this.lastMessage = lastMessage;
    }

    public String getMatchId() { return matchId; }
    public User getOtherUser() { return otherUser; }
    public int getMatchScorePercentage() { return matchScorePercentage; }
    public String getLastMessage() { return lastMessage; }
}
