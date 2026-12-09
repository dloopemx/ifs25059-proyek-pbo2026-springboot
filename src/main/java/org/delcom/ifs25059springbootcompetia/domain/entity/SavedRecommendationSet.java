package org.delcom.ifs25059springbootcompetia.domain.entity;

import java.time.LocalDateTime;

/** A saved preview of AI competition recommendations owned by one student. */
public class SavedRecommendationSet {
    private Long id;
    private Long accountId;
    private String recommendationsJson;
    private LocalDateTime savedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public String getRecommendationsJson() { return recommendationsJson; }
    public void setRecommendationsJson(String recommendationsJson) { this.recommendationsJson = recommendationsJson; }
    public LocalDateTime getSavedAt() { return savedAt; }
    public void setSavedAt(LocalDateTime savedAt) { this.savedAt = savedAt; }
}
