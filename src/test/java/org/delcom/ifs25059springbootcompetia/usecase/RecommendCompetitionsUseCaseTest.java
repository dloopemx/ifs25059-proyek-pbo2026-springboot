package org.delcom.ifs25059springbootcompetia.usecase;

import org.delcom.ifs25059springbootcompetia.domain.entity.RecommendationResponse;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentProfile;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;
import org.delcom.ifs25059springbootcompetia.domain.port.CompetitionRecommendationPort;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecommendCompetitionsUseCaseTest {
    @Test void executeRejectsMissingProfile() {
        CompetitionRecommendationPort port = mock(CompetitionRecommendationPort.class);
        RecommendCompetitionsUseCase useCase = new RecommendCompetitionsUseCase(port);
        assertThrows(ValidationException.class, () -> useCase.execute(null));
        verifyNoInteractions(port);
    }
    @Test void executeDelegatesToRecommendationPort() {
        CompetitionRecommendationPort port = mock(CompetitionRecommendationPort.class);
        StudentProfile profile = new StudentProfile();
        RecommendationResponse response = new RecommendationResponse("TEST", "prompt", java.util.List.of());
        when(port.generateRecommendations(profile)).thenReturn(response);
        assertSame(response, new RecommendCompetitionsUseCase(port).execute(profile));
        verify(port).generateRecommendations(profile);
    }
}
