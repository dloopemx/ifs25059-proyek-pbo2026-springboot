package org.delcom.ifs25059springbootcompetia.domain.entity;

import java.util.ArrayList;
import java.util.List;

public class StudentProfile {
    private String studentName = "Student";
    private String educationLevel = "Undergraduate (S1 / D4)";
    private String majorOrTrack = "Informatics / Computer Science";
    private List<String> interests = new ArrayList<>();
    private String customSkills = "";
    private String teamPreference = "ANY";
    private String targetScope = "National & Global";

    public StudentProfile() {}

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getEducationLevel() { return educationLevel; }
    public void setEducationLevel(String educationLevel) { this.educationLevel = educationLevel; }

    public String getMajorOrTrack() { return majorOrTrack; }
    public void setMajorOrTrack(String majorOrTrack) { this.majorOrTrack = majorOrTrack; }

    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) {
        this.interests = interests != null ? interests : new ArrayList<>();
    }

    public String getCustomSkills() { return customSkills; }
    public void setCustomSkills(String customSkills) {
        this.customSkills = customSkills != null ? customSkills : "";
    }

    public String getTeamPreference() { return teamPreference; }
    public void setTeamPreference(String teamPreference) {
        this.teamPreference = teamPreference != null ? teamPreference : "ANY";
    }

    public String getTargetScope() { return targetScope; }
    public void setTargetScope(String targetScope) {
        this.targetScope = targetScope != null ? targetScope : "National & Global";
    }
}
