package org.delcom.ifs25059springbootcompetia.support;

import org.delcom.ifs25059springbootcompetia.domain.entity.TeamApplication;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamApplicationRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory TeamApplicationRepository for unit tests. */
public class InMemoryTeamApplicationRepository implements TeamApplicationRepository {
    private final Map<Long, TeamApplication> store = new LinkedHashMap<>();
    private long sequence = 1;

    @Override public Optional<TeamApplication> findById(Long id) { return Optional.ofNullable(store.get(id)); }
    @Override public TeamApplication save(TeamApplication application) {
        if (application.getId() == null) application.setId(sequence++);
        store.put(application.getId(), application);
        return application;
    }
    @Override public List<TeamApplication> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean deleteById(Long id) { return store.remove(id) != null; }
    @Override public boolean existsByTeamIdAndApplicantId(Long teamId, Long applicantId) {
        return store.values().stream().anyMatch(a -> a.getTeamId().equals(teamId) && a.getApplicantId().equals(applicantId));
    }
    @Override public List<TeamApplication> findByApplicantIdOrderByCreatedAtDesc(Long applicantId) {
        return store.values().stream().filter(a -> a.getApplicantId().equals(applicantId)).toList();
    }
    @Override public List<TeamApplication> findByTeamIdOrderByCreatedAtDesc(Long teamId) {
        return store.values().stream().filter(a -> a.getTeamId().equals(teamId)).toList();
    }
}
