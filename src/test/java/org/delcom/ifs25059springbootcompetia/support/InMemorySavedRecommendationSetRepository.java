package org.delcom.ifs25059springbootcompetia.support;

import org.delcom.ifs25059springbootcompetia.domain.entity.SavedRecommendationSet;
import org.delcom.ifs25059springbootcompetia.domain.repository.SavedRecommendationSetRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory SavedRecommendationSetRepository for unit tests. */
public class InMemorySavedRecommendationSetRepository implements SavedRecommendationSetRepository {
    private final Map<Long, SavedRecommendationSet> store = new LinkedHashMap<>();
    private long sequence = 1;

    @Override public Optional<SavedRecommendationSet> findById(Long id) { return Optional.ofNullable(store.get(id)); }
    @Override public SavedRecommendationSet save(SavedRecommendationSet saved) {
        if (saved.getId() == null) saved.setId(sequence++);
        store.put(saved.getId(), saved);
        return saved;
    }
    @Override public List<SavedRecommendationSet> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean deleteById(Long id) { return store.remove(id) != null; }
    @Override public List<SavedRecommendationSet> findByAccountIdOrderBySavedAtDesc(Long accountId) {
        return store.values().stream().filter(s -> s.getAccountId().equals(accountId)).toList();
    }
}
