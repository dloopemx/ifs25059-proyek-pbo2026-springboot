package org.delcom.ifs25059springbootcompetia.domain.entity;

public class IndividualCompetition extends Competition {
    private String soloAdvantage = "Full creative ownership, zero coordination overhead, and 100% prize retention.";

    public IndividualCompetition() {
        setFormat("INDIVIDUAL");
    }

    @Override
    public String getParticipationSummary() {
        return "Solo Track — " + soloAdvantage;
    }

    public String getSoloAdvantage() { return soloAdvantage; }
    public void setSoloAdvantage(String soloAdvantage) {
        if (soloAdvantage != null && !soloAdvantage.isBlank()) {
            this.soloAdvantage = soloAdvantage;
        }
    }
}
