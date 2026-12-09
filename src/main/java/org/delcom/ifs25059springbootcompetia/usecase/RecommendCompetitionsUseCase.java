package org.delcom.ifs25059springbootcompetia.usecase;

import org.delcom.ifs25059springbootcompetia.domain.entity.RecommendationResponse;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentProfile;
import org.delcom.ifs25059springbootcompetia.domain.port.CompetitionRecommendationPort;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;

public final class RecommendCompetitionsUseCase {
    private final CompetitionRecommendationPort recommendationPort;
    public RecommendCompetitionsUseCase(CompetitionRecommendationPort recommendationPort) {
        this.recommendationPort = recommendationPort;
    }
    public RecommendationResponse execute(StudentProfile profile) {
        if (profile == null) throw new ValidationException("Profil mahasiswa wajib diisi.");
        return recommendationPort.generateRecommendations(profile);
    }
}
