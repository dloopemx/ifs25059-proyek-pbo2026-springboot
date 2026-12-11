package org.delcom.ifs25059springbootcompetia.adapter.ai;

import org.delcom.ifs25059springbootcompetia.domain.entity.Competition;
import org.delcom.ifs25059springbootcompetia.domain.entity.IndividualCompetition;
import org.delcom.ifs25059springbootcompetia.domain.entity.RecommendationResponse;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentProfile;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamCompetition;
import org.delcom.ifs25059springbootcompetia.domain.exception.DomainException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class OpenAiCompetitionRecommendationAdapterTest {
    private static final String VALID = """
            ```json
            [
              {"title":"Essay Nasional","organizer":"Uni","category":"Scientific Essays & Papers","scope":"National",
               "format":"individual","matchScore":150,"soloAdvantage":"Bebas atur waktu","tags":["Essay"]},
              {"title":"Hackathon","organizer":"Org","category":"Software & AI Hackathons","scope":"Global",
               "format":"TEAM","matchScore":-5,"recommendedTeamSize":4,"suggestedRoles":["Backend","UI"],"tags":["AI"]},
              {"title":"   ","category":"Software & AI Hackathons"},
              {"title":"Tanpa kategori","category":""}
            ]
            ```""";

    private OpenAiCompetitionRecommendationAdapter adapter(String key, Supplier<String> response) {
        return new OpenAiCompetitionRecommendationAdapter(new CompetitionPromptBuilder(), JsonMapper.builder().build(),
                new StubChatClient(key, response));
    }

    @Test void liveResultsAreParsedValidatedAndClamped() {
        RecommendationResponse response = adapter("key", () -> VALID).generateRecommendations(new StudentProfile());
        assertEquals(OpenAiCompetitionRecommendationAdapter.MODE_LIVE, response.getEngineMode());
        assertNull(response.getFallbackReason());
        assertTrue(response.getGeneratedPrompt().contains("=== USER PROMPT ==="));
        List<Competition> items = response.getRecommendations();
        assertEquals(2, items.size());
        IndividualCompetition solo = (IndividualCompetition) items.get(0);
        assertEquals("INDIVIDUAL", solo.getFormat());
        assertEquals(100, solo.getMatchScore());
        assertEquals("Bebas atur waktu", solo.getSoloAdvantage());
        assertEquals(List.of("Essay"), solo.getTags());
        TeamCompetition team = (TeamCompetition) items.get(1);
        assertEquals(0, team.getMatchScore());
        assertEquals(4, team.getRecommendedTeamSize());
        assertEquals(List.of("Backend", "UI"), team.getSuggestedRoles());
    }

    @Test void notConfiguredUsesLocalEngine() {
        RecommendationResponse response = adapter("", () -> { throw new AssertionError("must not call AI"); })
                .generateRecommendations(new StudentProfile());
        assertEquals(OpenAiCompetitionRecommendationAdapter.MODE_FALLBACK, response.getEngineMode());
        assertTrue(response.getFallbackReason().contains("OPENAI_KEY"));
        assertEquals(6, response.getRecommendations().size());
    }

    @Test void arrayWithoutValidItemsFallsBack() {
        RecommendationResponse response = adapter("key", () -> "[{\"title\":\"\",\"category\":\"\"}]")
                .generateRecommendations(new StudentProfile());
        assertEquals(OpenAiCompetitionRecommendationAdapter.MODE_FALLBACK, response.getEngineMode());
        assertTrue(response.getFallbackReason().contains("tidak mengembalikan"));
    }

    @Test void providerErrorsAreExplainedWithoutLeakingDetails() {
        assertTrue(fallbackReasonFor(new AiProviderException(401, "x")).contains("401"));
        assertTrue(fallbackReasonFor(new AiProviderException(403, "x")).contains("403"));
        assertTrue(fallbackReasonFor(new AiProviderException(429, "x")).contains("429"));
        assertTrue(fallbackReasonFor(new AiProviderException(500, "x")).contains("OPENAI_ENDPOINT"));
        assertTrue(fallbackReasonFor(new IllegalStateException("boom")).contains("OPENAI_ENDPOINT"));
    }

    @Test void nonArrayOrInvalidJsonFallsBack() {
        RecommendationResponse objectJson = adapter("key", () -> "{\"title\":\"x\"}").generateRecommendations(new StudentProfile());
        assertEquals(OpenAiCompetitionRecommendationAdapter.MODE_FALLBACK, objectJson.getEngineMode());
        RecommendationResponse brokenJson = adapter("key", () -> "not json at all").generateRecommendations(new StudentProfile());
        assertEquals(OpenAiCompetitionRecommendationAdapter.MODE_FALLBACK, brokenJson.getEngineMode());
        assertThrows(DomainException.class, () -> adapter("key", () -> "").parseCompetitions("{\"a\":1}"));
    }

    @Test void localCatalogueIsRankedByProfileFit() {
        StudentProfile profile = new StudentProfile();
        profile.setTeamPreference("INDIVIDUAL");
        profile.setTargetScope("Global");
        profile.setInterests(List.of("UI/UX & Product Design"));
        profile.setCustomSkills("Figma");
        List<Competition> ranked = adapter("", () -> "").buildSmartHeuristicRecommendations(profile);
        assertEquals("Taiwan International Student Design Competition (TISDC)", ranked.get(0).getTitle());
        assertTrue(ranked.stream().anyMatch(c -> c.getReason().contains("Figma")));
        for (int i = 1; i < ranked.size(); i++) {
            assertTrue(OpenAiCompetitionRecommendationAdapter.score(ranked.get(i - 1), profile)
                    >= OpenAiCompetitionRecommendationAdapter.score(ranked.get(i), profile));
        }
        StudentProfile teamProfile = new StudentProfile();
        teamProfile.setTeamPreference("TEAM");
        teamProfile.setTargetScope("National");
        List<Competition> teamRanked = adapter("", () -> "").buildSmartHeuristicRecommendations(teamProfile);
        assertEquals("GEMASTIK — Piranti Cerdas & Rekayasa Perangkat Lunak", teamRanked.get(0).getTitle());
        assertTrue(teamRanked.get(0).getReason().contains("Analytical & Prototyping"));
    }

    @Test void markdownFencesAreStrippedWithoutRegex() {
        assertEquals("[1]", OpenAiCompetitionRecommendationAdapter.stripCodeFence("```json\n[1]\n```"));
        assertEquals("[1]", OpenAiCompetitionRecommendationAdapter.stripCodeFence("```[1]```"));
        assertEquals("[1]", OpenAiCompetitionRecommendationAdapter.stripCodeFence("  [1]  "));
    }

    private String fallbackReasonFor(RuntimeException failure) {
        RecommendationResponse response = adapter("key", () -> { throw failure; }).generateRecommendations(new StudentProfile());
        assertEquals(OpenAiCompetitionRecommendationAdapter.MODE_FALLBACK, response.getEngineMode());
        return response.getFallbackReason();
    }
}
