package org.delcom.ifs25059springbootcompetia.domain.entity;

import java.util.ArrayList;
import java.util.List;

/** Polymorphic competition domain model returned by the recommendation engine. */
public abstract class Competition {
    private String title;
    private String organizer;
    private String category;
    private String scope;
    private String format;
    private int matchScore;
    private String estimatedPrepTime;
    private String prizePool;
    private String entryFee;
    private String reason;
    private String winningStrategy;
    private List<String> tags = new ArrayList<>();

    protected Competition() { }
    public abstract String getParticipationSummary();
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getOrganizer() { return organizer; }
    public void setOrganizer(String organizer) { this.organizer = organizer; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
    public String getEstimatedPrepTime() { return estimatedPrepTime; }
    public void setEstimatedPrepTime(String estimatedPrepTime) { this.estimatedPrepTime = estimatedPrepTime; }
    public String getPrizePool() { return prizePool; }
    public void setPrizePool(String prizePool) { this.prizePool = prizePool; }
    public String getEntryFee() { return entryFee; }
    public void setEntryFee(String entryFee) { this.entryFee = entryFee; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getWinningStrategy() { return winningStrategy; }
    public void setWinningStrategy(String winningStrategy) { this.winningStrategy = winningStrategy; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags != null ? tags : new ArrayList<>(); }
}
