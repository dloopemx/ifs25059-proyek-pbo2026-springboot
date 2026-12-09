package org.delcom.ifs25059springbootcompetia.domain.entity;

import java.util.List;

public class RecommendationResponse {
    private String engineMode;
    private String generatedPrompt;
    private List<Competition> recommendations;
    private String fallbackReason;

    public RecommendationResponse() {}

    public RecommendationResponse(String engineMode, String generatedPrompt, List<Competition> recommendations) {
        this.engineMode = engineMode;
        this.generatedPrompt = generatedPrompt;
        this.recommendations = recommendations;
    }

    public String getEngineMode() { return engineMode; }
    public void setEngineMode(String engineMode) { this.engineMode = engineMode; }

    public String getGeneratedPrompt() { return generatedPrompt; }
    public void setGeneratedPrompt(String generatedPrompt) { this.generatedPrompt = generatedPrompt; }

    public List<Competition> getRecommendations() { return recommendations; }
    public void setRecommendations(List<Competition> recommendations) { this.recommendations = recommendations; }

    public String getFallbackReason() { return fallbackReason; }
    public void setFallbackReason(String fallbackReason) { this.fallbackReason = fallbackReason; }
}
