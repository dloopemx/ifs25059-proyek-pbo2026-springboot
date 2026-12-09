package org.delcom.ifs25059springbootcompetia.domain.port;

import org.delcom.ifs25059springbootcompetia.domain.entity.RecommendationResponse;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentProfile;

public interface CompetitionRecommendationPort {
    RecommendationResponse generateRecommendations(StudentProfile profile);
}
