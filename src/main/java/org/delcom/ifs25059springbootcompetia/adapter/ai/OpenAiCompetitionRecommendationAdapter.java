package org.delcom.ifs25059springbootcompetia.adapter.ai;

import org.delcom.ifs25059springbootcompetia.domain.entity.Competition;
import org.delcom.ifs25059springbootcompetia.domain.entity.IndividualCompetition;
import org.delcom.ifs25059springbootcompetia.domain.entity.RecommendationResponse;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentProfile;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamCompetition;
import org.delcom.ifs25059springbootcompetia.domain.exception.DomainException;
import org.delcom.ifs25059springbootcompetia.domain.port.CompetitionRecommendationPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Generates competition recommendations through an OpenAI-compatible API (JSON-only prompt).
 * Invalid items are dropped; when the provider is not configured or fails, a local
 * heuristic catalogue keeps the feature usable and the reason is shown to the user.
 */
@Component
public class OpenAiCompetitionRecommendationAdapter implements CompetitionRecommendationPort {
    static final String MODE_LIVE = "OPENAI_COMPATIBLE_API";
    static final String MODE_FALLBACK = "COMPETIA_SMART_FALLBACK_ENGINE";
    private static final Logger LOG = LoggerFactory.getLogger(OpenAiCompetitionRecommendationAdapter.class);

    private final CompetitionPromptBuilder promptBuilder;
    private final ObjectMapper objectMapper;
    private final OpenAiChatClient chat;

    public OpenAiCompetitionRecommendationAdapter(CompetitionPromptBuilder promptBuilder, ObjectMapper objectMapper,
                                                  OpenAiChatClient chat) {
        this.promptBuilder = promptBuilder;
        this.objectMapper = objectMapper;
        this.chat = chat;
    }

    @Override
    public RecommendationResponse generateRecommendations(StudentProfile profile) {
        String previewPrompt = promptBuilder.buildCombinedPreview(profile);
        String fallbackReason;
        if (!chat.isConfigured()) {
            fallbackReason = "OPENAI_KEY belum diatur. COMPETIA menggunakan mesin rekomendasi lokal.";
        } else {
            try {
                String raw = chat.complete(promptBuilder.buildSystemInstruction(), promptBuilder.buildUserPrompt(profile),
                        0.65, Duration.ofSeconds(45));
                List<Competition> liveResults = parseCompetitions(raw);
                if (!liveResults.isEmpty()) {
                    return new RecommendationResponse(MODE_LIVE, previewPrompt, liveResults);
                }
                fallbackReason = "Layanan AI tidak mengembalikan rekomendasi yang valid. Mesin lokal digunakan.";
            } catch (RuntimeException exception) {
                // Never forward the provider's body or the API key to the browser.
                LOG.warn("Rekomendasi AI memakai fallback: {}", exception.getMessage());
                fallbackReason = describeProviderFailure(exception);
            }
        }
        RecommendationResponse fallback = new RecommendationResponse(MODE_FALLBACK, previewPrompt,
                buildSmartHeuristicRecommendations(profile));
        fallback.setFallbackReason(fallbackReason);
        return fallback;
    }

    static String describeProviderFailure(RuntimeException exception) {
        int status = exception instanceof AiProviderException provider ? provider.getStatus() : -1;
        return switch (status) {
            case 401 -> "API key penyedia AI tidak valid atau tidak terautentikasi (401). Rekomendasi lokal tetap ditampilkan.";
            case 403 -> "Penyedia AI menolak akses (403). Periksa API key, izin akun, endpoint, dan akses model. Rekomendasi lokal tetap ditampilkan.";
            case 429 -> "Kuota atau batas permintaan penyedia AI tercapai (429). Rekomendasi lokal tetap ditampilkan.";
            default -> "Penyedia AI sedang tidak dapat diakses atau responsnya tidak valid. Periksa OPENAI_ENDPOINT, OPENAI_MODEL, dan koneksi. Rekomendasi lokal tetap ditampilkan.";
        };
    }

    /** Parses a JSON array (markdown fences are stripped) and drops items without title or category. */
    List<Competition> parseCompetitions(String raw) {
        JsonNode array = objectMapper.readTree(stripCodeFence(raw));
        if (!array.isArray()) throw new DomainException("Respons AI harus berupa JSON array.");
        List<Competition> results = new ArrayList<>();
        for (JsonNode node : array) {
            Competition item = toCompetition(node);
            if (!item.getTitle().isBlank() && !item.getCategory().isBlank()) results.add(item);
        }
        return results;
    }

    /** Removes a surrounding markdown fence (```json ... ```) without using regular expressions. */
    static String stripCodeFence(String raw) {
        String text = raw.trim();
        if (text.startsWith("```")) {
            int lineBreak = text.indexOf('\n');
            text = lineBreak < 0 ? text.substring(3) : text.substring(lineBreak + 1);
        }
        if (text.endsWith("```")) text = text.substring(0, text.length() - 3);
        return text.trim();
    }

    private static Competition toCompetition(JsonNode node) {
        Competition item;
        if ("INDIVIDUAL".equalsIgnoreCase(node.path("format").asString("TEAM").trim())) {
            IndividualCompetition solo = new IndividualCompetition();
            solo.setSoloAdvantage(node.path("soloAdvantage").asString(""));
            item = solo;
        } else {
            TeamCompetition team = new TeamCompetition();
            team.setRecommendedTeamSize(node.path("recommendedTeamSize").asInt(3));
            team.setSuggestedRoles(strings(node.path("suggestedRoles")));
            item = team;
        }
        item.setTitle(node.path("title").asString("").trim());
        item.setOrganizer(node.path("organizer").asString("").trim());
        item.setCategory(node.path("category").asString("").trim());
        item.setScope(node.path("scope").asString("").trim());
        item.setMatchScore(Math.max(0, Math.min(100, node.path("matchScore").asInt(0))));
        item.setEstimatedPrepTime(node.path("estimatedPrepTime").asString(""));
        item.setPrizePool(node.path("prizePool").asString(""));
        item.setEntryFee(node.path("entryFee").asString(""));
        item.setReason(node.path("reason").asString(""));
        item.setWinningStrategy(node.path("winningStrategy").asString(""));
        item.setTags(strings(node.path("tags")));
        return item;
    }

    private static List<String> strings(JsonNode array) {
        List<String> values = new ArrayList<>();
        array.forEach(value -> values.add(value.asString("")));
        return values;
    }

    /** Relevance used to rank the local catalogue for the given profile. */
    static int score(Competition competition, StudentProfile profile) {
        return competition.getMatchScore()
                + (profile.getTeamPreference().equalsIgnoreCase(competition.getFormat()) ? 12 : 0)
                + (profile.getTargetScope().equalsIgnoreCase(competition.getScope()) ? 8 : 0)
                + (profile.getInterests().contains(competition.getCategory()) ? 10 : 0);
    }

    List<Competition> buildSmartHeuristicRecommendations(StudentProfile profile) {
        String major = profile.getMajorOrTrack();
        String skills = profile.getCustomSkills().isBlank() ? "Analytical & Prototyping" : profile.getCustomSkills();
        List<Competition> catalog = new ArrayList<>(List.of(
                team("GEMASTIK — Piranti Cerdas & Rekayasa Perangkat Lunak", "Puspresnas / Kemendikbudristek",
                        "Software & AI Hackathons", "National", 97, "4 - 6 Weeks", "Medali Nasional + Pembinaan Talenta", "Free Entry",
                        "Highly aligned with " + major + " background and technical skills (" + skills + "). Rewards end-to-end working software with measurable societal impact.",
                        "Demonstrate live system architecture, latency benchmarks, and real user validation metrics in your 5-minute pitch video.",
                        3, List.of("AI / Backend Engineer", "Frontend & UI Prototyper", "Product Strategist"),
                        List.of("GEMASTIK", "SoftwareEngineering", "AI", "National")),
                team("BINUS Study2Challenge — National UI/UX Product Innovation", "BINUS University",
                        "UI/UX & Product Design", "National", 95, "2 - 3 Weeks", "IDR 10,000,000 + National Finalist Certificate", "Free / Low Fee",
                        "Matches rapid prototyping and human-centered design capabilities. Ideal for translating complex workflows into intuitive mobile/web experiences.",
                        "Anchor every screen decision to usability testing SUS scores and clear SDG problem-solution traceability.",
                        3, List.of("UX Researcher", "UI Systems Designer", "Pitch Deck Lead"),
                        List.of("UIUX", "DesignThinking", "Prototyping", "SDG")),
                solo("National Scientific Policy & Innovation Essay Competition (LKTIN / SEKPOL)", "National University Consortium",
                        "Scientific Essays & Papers", "National", 93, "1 - 2 Weeks", "IDR 5,000,000 + Published Proceedings", "Free Entry",
                        "Leverages structured analytical writing and domain insight from " + major + " to propose actionable Indonesian policy frameworks.",
                        "Include a concrete implementation roadmap, stakeholder matrix, and quantitative feasibility projection.",
                        "Rapid iteration without scheduling bottlenecks; full authorship credit on academic CV.",
                        List.of("ScientificEssay", "PolicyInnovation", "SoloTrack")),
                team("Microsoft Imagine Cup — AI & Cloud Startup Track", "Microsoft Global Student",
                        "Software & AI Hackathons", "Global", 92, "4 - 8 Weeks", "USD 100,000 + Mentorship", "Free Entry",
                        "Global stage rewarding scalable AI-driven solutions built by student developers with strong engineering fundamentals.",
                        "Highlight cloud scalability, responsible AI guardrails, and validated early adopter feedback.",
                        4, List.of("ML Engineer", "Full-Stack Developer", "UX Designer", "Business Lead"),
                        List.of("Global", "ImagineCup", "AI", "Startup")),
                solo("Taiwan International Student Design Competition (TISDC)", "Ministry of Education Taiwan / iSee Taiwan",
                        "UI/UX & Product Design", "Global", 90, "2 - 3 Weeks", "USD 13,000 Grand Prix + International Certificate", "Free Entry",
                        "Prestigious international visual & digital design arena with zero registration fee and high portfolio prestige.",
                        "Craft a bold single visual metaphor tied directly to UN Sustainable Development Goals with crisp bilingual typography.",
                        "Complete artistic direction and zero entry cost for international recognition.",
                        List.of("Global", "TISDC", "VisualDesign", "FreeEntry")),
                team("Satria Data — Big Data & Predictive Modeling Challenge", "Puspresnas Kemendikbudristek",
                        "Data Science & Kaggle Tracks", "National", 89, "3 - 4 Weeks", "Medali Nasional + Sertifikat Puspresnas", "Free Entry",
                        "Directly exercises algorithmic reasoning, statistical validation, and Python data modeling skills.",
                        "Combine feature engineering with cross-validated ensemble models and clear executive storytelling.",
                        3, List.of("Data Scientist", "Feature Engineer", "Visualization Lead"),
                        List.of("DataScience", "Python", "SatriaData", "Analytics"))));
        catalog.sort(Comparator.comparingInt((Competition competition) -> score(competition, profile)).reversed());
        return catalog;
    }

    private static TeamCompetition team(String title, String organizer, String category, String scope, int matchScore,
                                        String prepTime, String prize, String fee, String reason, String strategy,
                                        int teamSize, List<String> roles, List<String> tags) {
        TeamCompetition item = new TeamCompetition();
        fill(item, title, organizer, category, scope, matchScore, prepTime, prize, fee, reason, strategy, tags);
        item.setRecommendedTeamSize(teamSize);
        item.setSuggestedRoles(roles);
        return item;
    }

    private static IndividualCompetition solo(String title, String organizer, String category, String scope, int matchScore,
                                              String prepTime, String prize, String fee, String reason, String strategy,
                                              String advantage, List<String> tags) {
        IndividualCompetition item = new IndividualCompetition();
        fill(item, title, organizer, category, scope, matchScore, prepTime, prize, fee, reason, strategy, tags);
        item.setSoloAdvantage(advantage);
        return item;
    }

    private static void fill(Competition item, String title, String organizer, String category, String scope, int matchScore,
                             String prepTime, String prize, String fee, String reason, String strategy, List<String> tags) {
        item.setTitle(title);
        item.setOrganizer(organizer);
        item.setCategory(category);
        item.setScope(scope);
        item.setMatchScore(matchScore);
        item.setEstimatedPrepTime(prepTime);
        item.setPrizePool(prize);
        item.setEntryFee(fee);
        item.setReason(reason);
        item.setWinningStrategy(strategy);
        item.setTags(tags);
    }
}
