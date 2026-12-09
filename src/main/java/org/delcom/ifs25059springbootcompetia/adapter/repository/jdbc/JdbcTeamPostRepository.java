package org.delcom.ifs25059springbootcompetia.adapter.repository.jdbc;

import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamPostRepository;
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
public class JdbcTeamPostRepository implements TeamPostRepository {
    private static final String SELECT = "SELECT id,title,description,category,required_skills,looking_for,max_members,current_members,owner_id,owner_name,created_at FROM team_posts ";
    private final JdbcTemplate jdbc;
    private final RowMapper<TeamPost> mapper = (rs, row) -> {
        TeamPost t = new TeamPost(); t.setId(rs.getLong("id")); t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description")); t.setCategory(rs.getString("category"));
        t.setRequiredSkills(rs.getString("required_skills")); t.setLookingFor(rs.getString("looking_for"));
        t.setMaxMembers(rs.getInt("max_members")); t.setCurrentMembers(rs.getInt("current_members"));
        t.setOwnerId(rs.getLong("owner_id")); t.setOwnerName(rs.getString("owner_name"));
        t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return t;
    };
    public JdbcTeamPostRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    @Override public Optional<TeamPost> findById(Long id) { return jdbc.query(SELECT + "WHERE id=?", mapper, id).stream().findFirst(); }
    @Override public List<TeamPost> findAll() { return findAllByOrderByCreatedAtDesc(); }
    @Override public List<TeamPost> findAllByOrderByCreatedAtDesc() { return jdbc.query(SELECT + "ORDER BY created_at DESC,id DESC", mapper); }
    @Override public List<TeamPost> findByOwnerIdOrderByCreatedAtDesc(Long ownerId) { return jdbc.query(SELECT + "WHERE owner_id=? ORDER BY created_at DESC,id DESC", mapper, ownerId); }
    @Override public boolean deleteById(Long id) { return jdbc.update("DELETE FROM team_posts WHERE id=?", id) > 0; }
    @Override public TeamPost save(TeamPost t) {
        LocalDateTime now = t.getCreatedAt() == null ? LocalDateTime.now() : t.getCreatedAt(); t.setCreatedAt(now);
        if (t.getId() == null) {
            String sql = "INSERT INTO team_posts(title,description,category,required_skills,looking_for,max_members,current_members,owner_id,owner_name,created_at) VALUES(?,?,?,?,?,?,?,?,?,?)";
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(c -> { PreparedStatement ps = c.prepareStatement(sql, new String[] {"id"}); bind(ps,t,now); return ps; }, keys);
            t.setId(Objects.requireNonNull(keys.getKey(), "Database tidak mengembalikan ID tim.").longValue());
        } else {
            jdbc.update("UPDATE team_posts SET title=?,description=?,category=?,required_skills=?,looking_for=?,max_members=?,current_members=?,owner_id=?,owner_name=? WHERE id=?",
                    t.getTitle(),t.getDescription(),t.getCategory(),t.getRequiredSkills(),t.getLookingFor(),t.getMaxMembers(),t.getCurrentMembers(),t.getOwnerId(),t.getOwnerName(),t.getId());
        }
        return t;
    }
    private static void bind(PreparedStatement ps, TeamPost t, LocalDateTime now) throws java.sql.SQLException {
        ps.setString(1,t.getTitle()); ps.setString(2,t.getDescription()); ps.setString(3,t.getCategory()); ps.setString(4,t.getRequiredSkills());
        ps.setString(5,t.getLookingFor()); ps.setInt(6,t.getMaxMembers()); ps.setInt(7,t.getCurrentMembers()); ps.setLong(8,t.getOwnerId());
        ps.setString(9,t.getOwnerName()); ps.setTimestamp(10,Timestamp.valueOf(now));
    }
}
