package org.delcom.ifs25059springbootcompetia.controller;

import org.delcom.ifs25059springbootcompetia.domain.entity.RecommendationResponse;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentProfile;
import org.delcom.ifs25059springbootcompetia.usecase.RecommendCompetitionsUseCase;
import org.delcom.ifs25059springbootcompetia.usecase.SaveRecommendationsUseCase;
import org.delcom.ifs25059springbootcompetia.domain.entity.SavedRecommendationSet;
import org.delcom.ifs25059springbootcompetia.framework.auth.AuthSession;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendCompetitionsUseCase recommendationService;
    private final SaveRecommendationsUseCase saveRecommendations;

    public RecommendationController(RecommendCompetitionsUseCase recommendationService,
                                    SaveRecommendationsUseCase saveRecommendations) {
        this.recommendationService = recommendationService;
        this.saveRecommendations = saveRecommendations;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "COMPETIA AI Competition Recommendation Engine"
        ));
    }

    @PostMapping("/match")
    public CompletableFuture<ResponseEntity<RecommendationResponse>> matchCompetitions(@RequestBody StudentProfile profile) {
        return CompletableFuture.supplyAsync(() -> ResponseEntity.ok(recommendationService.execute(profile)));
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveRecommendations(@Valid @RequestBody SaveRequest request, HttpSession session) {
        Long accountId = AuthSession.accountId(session);
        if (accountId == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Silakan masuk untuk menyimpan rekomendasi."));
        }
        SavedRecommendationSet saved = saveRecommendations.save(accountId, request.recommendationsJson());
        return ResponseEntity.status(201).body(Map.of("id", saved.getId(), "savedAt", saved.getSavedAt().toString()));
    }

    @GetMapping("/saved")
    public ResponseEntity<?> savedRecommendations(HttpSession session) {
        Long accountId = AuthSession.accountId(session);
        if (accountId == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Silakan masuk untuk melihat rekomendasi tersimpan."));
        }
        List<SavedRecommendationSet> saved = saveRecommendations.listSaved(accountId);
        return ResponseEntity.ok(saved);
    }

    public record SaveRequest(@NotBlank @Size(max = 300000) String recommendationsJson) { }
}
