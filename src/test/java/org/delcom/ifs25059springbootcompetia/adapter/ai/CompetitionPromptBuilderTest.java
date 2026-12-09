package org.delcom.ifs25059springbootcompetia.adapter.ai;

import org.delcom.ifs25059springbootcompetia.domain.entity.StudentProfile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CompetitionPromptBuilderTest {
    private final CompetitionPromptBuilder builder = new CompetitionPromptBuilder();

    @Test void systemInstructionRequiresJsonOnlyArray() {
        String system = builder.buildSystemInstruction();
        assertTrue(system.contains("valid pure JSON Array"));
        assertTrue(system.contains("\"matchScore\""));
    }

    @Test void userPromptUsesDefaultsWhenInterestsAndSkillsAreEmpty() {
        StudentProfile profile = new StudentProfile();
        String prompt = builder.buildUserPrompt(profile);
        assertTrue(prompt.contains("Software & AI Hackathons, UI/UX & Product Design"));
        assertTrue(prompt.contains("Problem Solving, Prototyping, Research"));
        assertTrue(prompt.contains("balanced mix"));
    }

    @Test void userPromptReflectsProfileAndFormatPreference() {
        StudentProfile profile = new StudentProfile();
        profile.setStudentName("Ani");
        profile.setInterests(List.of("Scientific Essays & Papers", "Data Science & Kaggle Tracks"));
        profile.setCustomSkills("Python, R");
        profile.setTeamPreference("INDIVIDUAL");
        String solo = builder.buildUserPrompt(profile);
        assertTrue(solo.contains("Ani"));
        assertTrue(solo.contains("Scientific Essays & Papers, Data Science & Kaggle Tracks"));
        assertTrue(solo.contains("Python, R"));
        assertTrue(solo.contains("Prioritize INDIVIDUAL"));
        profile.setTeamPreference("TEAM");
        assertTrue(builder.buildUserPrompt(profile).contains("Prioritize TEAM"));
    }

    @Test void combinedPreviewContainsBothParts() {
        String preview = builder.buildCombinedPreview(new StudentProfile());
        assertTrue(preview.startsWith("=== SYSTEM INSTRUCTION ==="));
        assertTrue(preview.contains("=== USER PROMPT ==="));
    }
}
