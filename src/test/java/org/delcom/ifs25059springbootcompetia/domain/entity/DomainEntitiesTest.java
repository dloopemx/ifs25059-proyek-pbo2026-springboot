package org.delcom.ifs25059springbootcompetia.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DomainEntitiesTest {

    @Test void individualCompetitionKeepsDefaultAdvantageForBlankValues() {
        IndividualCompetition solo = new IndividualCompetition();
        assertEquals("INDIVIDUAL", solo.getFormat());
        String defaultAdvantage = solo.getSoloAdvantage();
        solo.setSoloAdvantage(null);
        solo.setSoloAdvantage("   ");
        assertEquals(defaultAdvantage, solo.getSoloAdvantage());
        solo.setSoloAdvantage("Fokus penuh");
        assertEquals("Fokus penuh", solo.getSoloAdvantage());
        assertEquals("Solo Track — Fokus penuh", solo.getParticipationSummary());
    }

    @Test void teamCompetitionValidatesSizeAndRoles() {
        TeamCompetition team = new TeamCompetition();
        assertEquals("TEAM", team.getFormat());
        team.setRecommendedTeamSize(0);
        assertEquals(3, team.getRecommendedTeamSize());
        team.setRecommendedTeamSize(5);
        assertEquals(5, team.getRecommendedTeamSize());
        team.setSuggestedRoles(null);
        assertTrue(team.getSuggestedRoles().isEmpty());
        team.setSuggestedRoles(List.of("Backend"));
        assertEquals(List.of("Backend"), team.getSuggestedRoles());
        assertEquals("Team Track (5 Members) — Cross-functional collaboration.", team.getParticipationSummary());
    }

    @Test void competitionStoresAllAttributes() {
        TeamCompetition item = new TeamCompetition();
        item.setTitle("GEMASTIK");
        item.setOrganizer("Puspresnas");
        item.setCategory("Software & AI Hackathons");
        item.setScope("National");
        item.setFormat("TEAM");
        item.setMatchScore(90);
        item.setEstimatedPrepTime("4 Weeks");
        item.setPrizePool("Medali");
        item.setEntryFee("Free");
        item.setReason("Cocok");
        item.setWinningStrategy("Demo");
        item.setTags(null);
        assertTrue(item.getTags().isEmpty());
        item.setTags(List.of("AI"));
        assertEquals("GEMASTIK", item.getTitle());
        assertEquals("Puspresnas", item.getOrganizer());
        assertEquals("Software & AI Hackathons", item.getCategory());
        assertEquals("National", item.getScope());
        assertEquals("TEAM", item.getFormat());
        assertEquals(90, item.getMatchScore());
        assertEquals("4 Weeks", item.getEstimatedPrepTime());
        assertEquals("Medali", item.getPrizePool());
        assertEquals("Free", item.getEntryFee());
        assertEquals("Cocok", item.getReason());
        assertEquals("Demo", item.getWinningStrategy());
        assertEquals(List.of("AI"), item.getTags());
    }

    @Test void studentProfileUsesDefaultsForNullValues() {
        StudentProfile profile = new StudentProfile();
        profile.setStudentName("Ani");
        profile.setEducationLevel("S1");
        profile.setMajorOrTrack("Informatika");
        profile.setInterests(null);
        profile.setCustomSkills(null);
        profile.setTeamPreference(null);
        profile.setTargetScope(null);
        assertEquals("Ani", profile.getStudentName());
        assertEquals("S1", profile.getEducationLevel());
        assertEquals("Informatika", profile.getMajorOrTrack());
        assertTrue(profile.getInterests().isEmpty());
        assertEquals("", profile.getCustomSkills());
        assertEquals("ANY", profile.getTeamPreference());
        assertEquals("National & Global", profile.getTargetScope());
        profile.setInterests(List.of("UI/UX & Product Design"));
        profile.setCustomSkills("Figma");
        profile.setTeamPreference("TEAM");
        profile.setTargetScope("Global");
        assertEquals(List.of("UI/UX & Product Design"), profile.getInterests());
        assertEquals("Figma", profile.getCustomSkills());
        assertEquals("TEAM", profile.getTeamPreference());
        assertEquals("Global", profile.getTargetScope());
    }

    @Test void recommendationResponseHoldsResultAndFallbackReason() {
        RecommendationResponse empty = new RecommendationResponse();
        empty.setEngineMode("MODE");
        empty.setGeneratedPrompt("prompt");
        empty.setRecommendations(List.of());
        empty.setFallbackReason("reason");
        assertEquals("MODE", empty.getEngineMode());
        assertEquals("prompt", empty.getGeneratedPrompt());
        assertTrue(empty.getRecommendations().isEmpty());
        assertEquals("reason", empty.getFallbackReason());
        RecommendationResponse full = new RecommendationResponse("LIVE", "p", List.of(new TeamCompetition()));
        assertEquals(1, full.getRecommendations().size());
        assertNull(full.getFallbackReason());
    }

    @Test void accountApplicationPostAndSavedSetKeepTheirFields() {
        LocalDateTime now = LocalDateTime.now();
        StudentAccount account = new StudentAccount();
        assertEquals("USER", account.getRole());
        account.setRole(null);
        assertEquals("USER", account.getRole());
        account.setRole("ADMIN");
        account.setId(1L); account.setFullName("Ani"); account.setEmail("ani@x.id"); account.setPasswordHash("h");
        account.setUniversity("IT Del"); account.setMajor("IF"); account.setEducationLevel("S1");
        account.setSkills("Java"); account.setInterests("AI"); account.setPhotoPath("/uploads/a.png"); account.setCreatedAt(now);
        assertEquals("ADMIN", account.getRole());
        assertEquals(1L, account.getId());
        assertEquals("Ani", account.getFullName());
        assertEquals("ani@x.id", account.getEmail());
        assertEquals("h", account.getPasswordHash());
        assertEquals("IT Del", account.getUniversity());
        assertEquals("IF", account.getMajor());
        assertEquals("S1", account.getEducationLevel());
        assertEquals("Java", account.getSkills());
        assertEquals("AI", account.getInterests());
        assertEquals("/uploads/a.png", account.getPhotoPath());
        assertEquals(now, account.getCreatedAt());

        TeamApplication application = new TeamApplication();
        assertEquals("PENDING", application.getStatus());
        application.setId(2L); application.setTeamId(3L); application.setApplicantId(4L); application.setApplicantName("Budi");
        application.setNote("Halo"); application.setStatus("ACCEPTED"); application.setCreatedAt(now);
        assertEquals(2L, application.getId());
        assertEquals(3L, application.getTeamId());
        assertEquals(4L, application.getApplicantId());
        assertEquals("Budi", application.getApplicantName());
        assertEquals("Halo", application.getNote());
        assertEquals("ACCEPTED", application.getStatus());
        assertEquals(now, application.getCreatedAt());

        TeamPost post = new TeamPost();
        post.setId(5L); post.setTitle("Tim"); post.setDescription("Desc"); post.setCategory("Cat"); post.setRequiredSkills("Java");
        post.setLookingFor("UI"); post.setMaxMembers(4); post.setCurrentMembers(2); post.setOwnerId(1L); post.setOwnerName("Ani");
        post.setCreatedAt(now);
        assertEquals(5L, post.getId());
        assertEquals("Tim", post.getTitle());
        assertEquals("Desc", post.getDescription());
        assertEquals("Cat", post.getCategory());
        assertEquals("Java", post.getRequiredSkills());
        assertEquals("UI", post.getLookingFor());
        assertEquals(4, post.getMaxMembers());
        assertEquals(2, post.getCurrentMembers());
        assertEquals(1L, post.getOwnerId());
        assertEquals("Ani", post.getOwnerName());
        assertEquals(now, post.getCreatedAt());

        SavedRecommendationSet saved = new SavedRecommendationSet();
        saved.setId(6L); saved.setAccountId(1L); saved.setRecommendationsJson("{}"); saved.setSavedAt(now);
        assertEquals(6L, saved.getId());
        assertEquals(1L, saved.getAccountId());
        assertEquals("{}", saved.getRecommendationsJson());
        assertEquals(now, saved.getSavedAt());
    }
}
