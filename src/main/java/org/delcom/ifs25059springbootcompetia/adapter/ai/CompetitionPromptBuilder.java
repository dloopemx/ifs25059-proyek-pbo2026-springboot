package org.delcom.ifs25059springbootcompetia.adapter.ai;

import org.delcom.ifs25059springbootcompetia.domain.entity.StudentProfile;
import org.springframework.stereotype.Component;

@Component
public class CompetitionPromptBuilder {

    public String buildSystemInstruction() {
        return """
                You are COMPETIA AI, an elite academic and technology competition advisor for high school and university students across Indonesia and global arenas.
                
                CORE OBJECTIVE:
                Analyze the student's profile and recommend exactly 6 realistic, high-impact competitions (e.g., GEMASTIK, PKM, LIDM, Satria Data, UI/UX Design Challenges, Software & AI Hackathons, Scientific Essay Contests, Business Plan & Case Competitions, ICPC, Kaggle, Imagine Cup, TISDC).
                
                STRICT RULES:
                1. Align recommendations with education level, major/track, selected tracks, technical/creative tools, scope, and team format (INDIVIDUAL vs TEAM).
                2. Provide personalized match reasoning and actionable rubric-aligned winning strategies.
                3. Output MUST be a valid pure JSON Array with NO markdown fences and NO extra commentary.
                4. Follow this exact JSON schema for every object:
                [
                  {
                    "title": "Specific Competition Title",
                    "organizer": "Official Organizer",
                    "category": "Software & AI Hackathons | UI/UX & Product Design | Scientific Essays & Papers | Business Plan & Case Study | Data Science & Kaggle Tracks | Last-Minute & Free Entry",
                    "scope": "National or Global",
                    "format": "INDIVIDUAL or TEAM",
                    "matchScore": 96,
                    "estimatedPrepTime": "3 - 4 Weeks",
                    "prizePool": "IDR 15,000,000 + National Finalist Certificate",
                    "entryFee": "Free Entry",
                    "reason": "Two concise sentences explaining semantic fit with the student's skills and academic track.",
                    "winningStrategy": "Actionable rubric insight to maximize podium probability.",
                    "soloAdvantage": "Key benefit of solo participation (if INDIVIDUAL)",
                    "recommendedTeamSize": 3,
                    "suggestedRoles": ["Role 1", "Role 2", "Role 3"],
                    "tags": ["Tag1", "Tag2", "Tag3"]
                  }
                ]
                """;
    }

    public String buildUserPrompt(StudentProfile profile) {
        String interestsStr = profile.getInterests().isEmpty()
                ? "Software & AI Hackathons, UI/UX & Product Design"
                : String.join(", ", profile.getInterests());

        String skillsStr = profile.getCustomSkills().isBlank()
                ? "Problem Solving, Prototyping, Research"
                : profile.getCustomSkills();

        String formatInstruction = switch (profile.getTeamPreference()) {
            case "INDIVIDUAL" -> "Prioritize INDIVIDUAL solo competitions.";
            case "TEAM" -> "Prioritize TEAM collaborative competitions.";
            default -> "Provide a balanced mix of INDIVIDUAL and TEAM competitions.";
        };

        return String.format("""
                Generate 6 tailored competition recommendations for this student profile:
                - Student Name: %s
                - Education Level: %s
                - Academic Major / Track: %s
                - Preferred Competition Tracks: %s
                - Technical & Creative Skills: %s
                - Format Preference: %s (%s)
                - Target Arena Scope: %s
                
                Return pure JSON Array matching the schema in System Instruction.
                """,
                profile.getStudentName(),
                profile.getEducationLevel(),
                profile.getMajorOrTrack(),
                interestsStr,
                skillsStr,
                profile.getTeamPreference(),
                formatInstruction,
                profile.getTargetScope()
        );
    }

    public String buildCombinedPreview(StudentProfile profile) {
        return "=== SYSTEM INSTRUCTION ==="
                + System.lineSeparator()
                + buildSystemInstruction().trim()
                + System.lineSeparator()
                + System.lineSeparator()
                + "=== USER PROMPT ==="
                + System.lineSeparator()
                + buildUserPrompt(profile).trim();
    }
}
