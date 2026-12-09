package org.delcom.ifs25059springbootcompetia.adapter.repository.jdbc;

import org.delcom.ifs25059springbootcompetia.domain.entity.SavedRecommendationSet;
import org.delcom.ifs25059springbootcompetia.domain.repository.SavedRecommendationSetRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class JdbcSavedRecommendationSetRepository implements SavedRecommendationSetRepository {
    private static final String SELECT = "SELECT id,account_id,recommendations_json,saved_at FROM saved_recommendation_sets ";
    private final JdbcTemplate jdbc;
    private final RowMapper<SavedRecommendationSet> mapper = (rs, row) -> {
        SavedRecommendationSet saved = new SavedRecommendationSet();
        saved.setId(rs.getLong("id"));
        saved.setAccountId(rs.getLong("account_id"));
        saved.setRecommendationsJson(rs.getString("recommendations_json"));
        saved.setSavedAt(rs.getTimestamp("saved_at").toLocalDateTime());
        return saved;
    };

    public JdbcSavedRecommendationSetRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override public Optional<SavedRecommendationSet> findById(Long id) {
        return jdbc.query(SELECT + "WHERE id=?", mapper, id).stream().findFirst();
    }

    @Override public List<SavedRecommendationSet> findAll() {
        return jdbc.query(SELECT + "ORDER BY saved_at DESC,id DESC", mapper);
    }

    @Override public List<SavedRecommendationSet> findByAccountIdOrderBySavedAtDesc(Long accountId) {
        return jdbc.query(SELECT + "WHERE account_id=? ORDER BY saved_at DESC,id DESC", mapper, accountId);
    }

    @Override public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM saved_recommendation_sets WHERE id=?", id) > 0;
    }

    @Override public SavedRecommendationSet save(SavedRecommendationSet saved) {
        LocalDateTime now = saved.getSavedAt() == null ? LocalDateTime.now() : saved.getSavedAt();
        saved.setSavedAt(now);
        if (saved.getId() == null) {
            String sql = "INSERT INTO saved_recommendation_sets(account_id,recommendations_json,saved_at) VALUES(?,?,?)";
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(sql, new String[] {"id"});
                statement.setLong(1, saved.getAccountId());
                statement.setString(2, saved.getRecommendationsJson());
                statement.setTimestamp(3, Timestamp.valueOf(now));
                return statement;
            }, keys);
            saved.setId(Objects.requireNonNull(keys.getKey(), "Database tidak mengembalikan ID penyimpanan rekomendasi.").longValue());
        } else {
            jdbc.update("UPDATE saved_recommendation_sets SET account_id=?,recommendations_json=? WHERE id=?",
                    saved.getAccountId(), saved.getRecommendationsJson(), saved.getId());
        }
        return saved;
    }
}
