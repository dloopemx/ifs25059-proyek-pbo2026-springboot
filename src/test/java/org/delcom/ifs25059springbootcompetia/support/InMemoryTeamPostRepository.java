package org.delcom.ifs25059springbootcompetia.support;

import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamPostRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory TeamPostRepository for unit tests. */
public class InMemoryTeamPostRepository implements TeamPostRepository {
    private final Map<Long, TeamPost> store = new LinkedHashMap<>();
    private long sequence = 1;

    @Override public Optional<TeamPost> findById(Long id) { return Optional.ofNullable(store.get(id)); }
    @Override public TeamPost save(TeamPost team) {
        if (team.getId() == null) team.setId(sequence++);
        if (team.getCreatedAt() == null) team.setCreatedAt(LocalDateTime.now().plusNanos(team.getId()));
        store.put(team.getId(), team);
        return team;
    }
    @Override public List<TeamPost> findAll() { return findAllByOrderByCreatedAtDesc(); }
    @Override public boolean deleteById(Long id) { return store.remove(id) != null; }
    @Override public List<TeamPost> findAllByOrderByCreatedAtDesc() {
        List<TeamPost> result = new ArrayList<>(store.values());
        result.sort(Comparator.comparing(TeamPost::getCreatedAt).reversed());
        return result;
    }
    @Override public List<TeamPost> findByOwnerIdOrderByCreatedAtDesc(Long ownerId) {
        return findAllByOrderByCreatedAtDesc().stream().filter(t -> t.getOwnerId().equals(ownerId)).toList();
    }
}
