package org.delcom.ifs25059springbootcompetia.usecase;

import org.delcom.ifs25059springbootcompetia.domain.entity.SavedRecommendationSet;
import org.delcom.ifs25059springbootcompetia.domain.exception.EntityNotFoundException;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;
import org.delcom.ifs25059springbootcompetia.domain.repository.SavedRecommendationSetRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;

import java.time.LocalDateTime;
import java.util.List;

/** Persists an AI result only after the user has previewed and explicitly accepted it. */
public final class SaveRecommendationsUseCase {
    private static final int MAX_JSON_LENGTH = 300_000;
    private final StudentAccountRepository accounts;
    private final SavedRecommendationSetRepository savedSets;

    public SaveRecommendationsUseCase(StudentAccountRepository accounts, SavedRecommendationSetRepository savedSets) {
        this.accounts = accounts;
        this.savedSets = savedSets;
    }

    public SavedRecommendationSet save(Long accountId, String recommendationsJson) {
        requireAccount(accountId);
        if (recommendationsJson == null || recommendationsJson.isBlank()) {
            throw new ValidationException("Hasil rekomendasi belum tersedia untuk disimpan.");
        }
        String payload = recommendationsJson.trim();
        if (payload.length() > MAX_JSON_LENGTH || !payload.startsWith("{") || !payload.endsWith("}")
                || !payload.contains("\"recommendations\"")) {
            throw new ValidationException("Data rekomendasi tidak valid atau terlalu besar.");
        }
        SavedRecommendationSet saved = new SavedRecommendationSet();
        saved.setAccountId(accountId);
        saved.setRecommendationsJson(payload);
        saved.setSavedAt(LocalDateTime.now());
        return savedSets.save(saved);
    }

    public List<SavedRecommendationSet> listSaved(Long accountId) {
        requireAccount(accountId);
        return savedSets.findByAccountIdOrderBySavedAtDesc(accountId);
    }

    private void requireAccount(Long accountId) {
        if (accountId == null || accounts.findById(accountId).isEmpty()) {
            throw new EntityNotFoundException("Akun tidak ditemukan. Silakan masuk kembali.");
        }
    }
}
