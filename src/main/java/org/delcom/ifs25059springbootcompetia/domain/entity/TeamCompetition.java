package org.delcom.ifs25059springbootcompetia.domain.entity;

import java.util.ArrayList;
import java.util.List;

public class TeamCompetition extends Competition {
    private int recommendedTeamSize = 3;
    private List<String> suggestedRoles = new ArrayList<>();

    public TeamCompetition() {
        setFormat("TEAM");
    }

    @Override
    public String getParticipationSummary() {
        return "Team Track (" + recommendedTeamSize + " Members) — Cross-functional collaboration.";
    }

    public int getRecommendedTeamSize() { return recommendedTeamSize; }
    public void setRecommendedTeamSize(int recommendedTeamSize) {
        this.recommendedTeamSize = recommendedTeamSize > 0 ? recommendedTeamSize : 3;
    }

    public List<String> getSuggestedRoles() { return suggestedRoles; }
    public void setSuggestedRoles(List<String> suggestedRoles) {
        this.suggestedRoles = suggestedRoles != null ? suggestedRoles : new ArrayList<>();
    }
}
