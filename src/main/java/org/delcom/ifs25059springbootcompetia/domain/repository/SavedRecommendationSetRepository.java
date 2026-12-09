package org.delcom.ifs25059springbootcompetia.domain.repository;

import org.delcom.ifs25059springbootcompetia.domain.entity.SavedRecommendationSet;
import java.util.List;

public interface SavedRecommendationSetRepository extends IRepository<SavedRecommendationSet, Long> {
    List<SavedRecommendationSet> findByAccountIdOrderBySavedAtDesc(Long accountId);
}
