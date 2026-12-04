package com.example.valencialostandfound.models;

public class MatchResult {
    private String matchId;
    private ItemRecord lostItem;
    private ItemRecord foundItem;
    private int matchConfidencePercentage; // e.g. 92%
    private String matchReason; // e.g., "Category: Wallet/ID, Color: Brown, Location: Poblacion"
    private boolean isVerifiedByModerator;

    public MatchResult(String matchId, ItemRecord lostItem, ItemRecord foundItem, int matchConfidencePercentage, String matchReason, boolean isVerifiedByModerator) {
        this.matchId = matchId;
        this.lostItem = lostItem;
        this.foundItem = foundItem;
        this.matchConfidencePercentage = matchConfidencePercentage;
        this.matchReason = matchReason;
        this.isVerifiedByModerator = isVerifiedByModerator;
    }

    public String getMatchId() { return matchId; }
    public ItemRecord getLostItem() { return lostItem; }
    public ItemRecord getFoundItem() { return foundItem; }
    public int getMatchConfidencePercentage() { return matchConfidencePercentage; }
    public String getMatchReason() { return matchReason; }
    public boolean isVerifiedByModerator() { return isVerifiedByModerator; }
    public void setVerifiedByModerator(boolean verified) { isVerifiedByModerator = verified; }
}