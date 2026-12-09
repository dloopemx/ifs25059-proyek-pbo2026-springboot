package org.delcom.ifs25059springbootcompetia.adapter.repository.jdbc;

import org.delcom.ifs25059springbootcompetia.domain.entity.TeamApplication;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamApplicationRepository;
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
public class JdbcTeamApplicationRepository implements TeamApplicationRepository {
    private static final String SELECT = "SELECT id,team_id,applicant_id,applicant_name,note,status,created_at FROM team_applications ";
    private final JdbcTemplate jdbc;
    private final RowMapper<TeamApplication> mapper = (rs,row) -> {
        TeamApplication a = new TeamApplication(); a.setId(rs.getLong("id")); a.setTeamId(rs.getLong("team_id"));
        a.setApplicantId(rs.getLong("applicant_id")); a.setApplicantName(rs.getString("applicant_name"));
        a.setNote(rs.getString("note")); a.setStatus(rs.getString("status"));
        a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return a;
    };
    public JdbcTeamApplicationRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    @Override public Optional<TeamApplication> findById(Long id) { return jdbc.query(SELECT + "WHERE id=?",mapper,id).stream().findFirst(); }
    @Override public List<TeamApplication> findAll() { return jdbc.query(SELECT + "ORDER BY created_at DESC,id DESC",mapper); }
    @Override public boolean existsByTeamIdAndApplicantId(Long teamId, Long applicantId) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT COUNT(*) > 0 FROM team_applications WHERE team_id=? AND applicant_id=?", Boolean.class, teamId, applicantId));
    }
    @Override public List<TeamApplication> findByApplicantIdOrderByCreatedAtDesc(Long applicantId) { return jdbc.query(SELECT + "WHERE applicant_id=? ORDER BY created_at DESC,id DESC",mapper,applicantId); }
    @Override public List<TeamApplication> findByTeamIdOrderByCreatedAtDesc(Long teamId) { return jdbc.query(SELECT + "WHERE team_id=? ORDER BY created_at DESC,id DESC",mapper,teamId); }
    @Override public boolean deleteById(Long id) { return jdbc.update("DELETE FROM team_applications WHERE id=?",id)>0; }
    @Override public TeamApplication save(TeamApplication a) {
        LocalDateTime now = a.getCreatedAt() == null ? LocalDateTime.now() : a.getCreatedAt(); a.setCreatedAt(now);
        if (a.getStatus() == null || a.getStatus().isBlank()) a.setStatus("PENDING");
        if (a.getId()==null) {
            String sql="INSERT INTO team_applications(team_id,applicant_id,applicant_name,note,status,created_at) VALUES(?,?,?,?,?,?)";
            KeyHolder keys=new GeneratedKeyHolder();
            jdbc.update(c->{PreparedStatement ps=c.prepareStatement(sql,new String[] {"id"}); bind(ps,a,now); return ps;},keys);
            a.setId(Objects.requireNonNull(keys.getKey(), "Database tidak mengembalikan ID aplikasi tim.").longValue());
        } else {
            jdbc.update("UPDATE team_applications SET team_id=?,applicant_id=?,applicant_name=?,note=?,status=? WHERE id=?",
                    a.getTeamId(),a.getApplicantId(),a.getApplicantName(),a.getNote(),a.getStatus(),a.getId());
        }
        return a;
    }
    private static void bind(PreparedStatement ps,TeamApplication a,LocalDateTime now)throws java.sql.SQLException{
        ps.setLong(1,a.getTeamId());ps.setLong(2,a.getApplicantId());ps.setString(3,a.getApplicantName());ps.setString(4,a.getNote());
        ps.setString(5,a.getStatus());ps.setTimestamp(6,Timestamp.valueOf(now));
    }
}
