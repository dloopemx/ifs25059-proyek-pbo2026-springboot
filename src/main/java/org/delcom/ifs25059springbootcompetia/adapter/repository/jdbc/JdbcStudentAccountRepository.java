package org.delcom.ifs25059springbootcompetia.adapter.repository.jdbc;

import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;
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
public class JdbcStudentAccountRepository implements StudentAccountRepository {
    private static final String SELECT = "SELECT id, full_name, email, password_hash, university, major, education_level, skills, interests, role, photo_path, created_at FROM student_accounts ";
    private final JdbcTemplate jdbc;
    private final RowMapper<StudentAccount> mapper = (rs, row) -> {
        StudentAccount account = new StudentAccount();
        account.setId(rs.getLong("id"));
        account.setFullName(rs.getString("full_name"));
        account.setEmail(rs.getString("email"));
        account.setPasswordHash(rs.getString("password_hash"));
        account.setUniversity(rs.getString("university"));
        account.setMajor(rs.getString("major"));
        account.setEducationLevel(rs.getString("education_level"));
        account.setSkills(rs.getString("skills"));
        account.setInterests(rs.getString("interests"));
        account.setRole(rs.getString("role"));
        account.setPhotoPath(rs.getString("photo_path"));
        account.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return account;
    };

    public JdbcStudentAccountRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override public Optional<StudentAccount> findById(Long id) {
        return jdbc.query(SELECT + "WHERE id = ?", mapper, id).stream().findFirst();
    }
    @Override public Optional<StudentAccount> findByEmailIgnoreCase(String email) {
        return jdbc.query(SELECT + "WHERE LOWER(email) = LOWER(?)", mapper, email).stream().findFirst();
    }
    @Override public boolean existsByEmailIgnoreCase(String email) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT COUNT(*) > 0 FROM student_accounts WHERE LOWER(email) = LOWER(?)", Boolean.class, email));
    }
    @Override public List<StudentAccount> findAll() {
        return jdbc.query(SELECT + "ORDER BY created_at DESC", mapper);
    }
    @Override public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM student_accounts WHERE id = ?", id) > 0;
    }
    @Override public StudentAccount save(StudentAccount a) {
        LocalDateTime now = a.getCreatedAt() == null ? LocalDateTime.now() : a.getCreatedAt();
        a.setCreatedAt(now);
        if (a.getRole().isBlank()) a.setRole("USER");
        if (a.getId() == null) {
            String sql = "INSERT INTO student_accounts(full_name,email,password_hash,university,major,education_level,skills,interests,role,photo_path,created_at) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                // Request only the generated ID; PostgreSQL may otherwise return the full inserted row.
                PreparedStatement ps = connection.prepareStatement(sql, new String[] {"id"});
                bind(ps, a, now);
                return ps;
            }, keys);
            a.setId(Objects.requireNonNull(keys.getKey(), "Database tidak mengembalikan ID akun baru.").longValue());
        } else {
            String sql = "UPDATE student_accounts SET full_name=?,email=?,password_hash=?,university=?,major=?,education_level=?,skills=?,interests=?,role=?,photo_path=? WHERE id=?";
            jdbc.update(sql, a.getFullName(), a.getEmail(), a.getPasswordHash(), a.getUniversity(), a.getMajor(),
                    a.getEducationLevel(), a.getSkills(), a.getInterests(), a.getRole(), a.getPhotoPath(), a.getId());
        }
        return a;
    }
    private static void bind(PreparedStatement ps, StudentAccount a, LocalDateTime now) throws java.sql.SQLException {
        ps.setString(1, a.getFullName()); ps.setString(2, a.getEmail()); ps.setString(3, a.getPasswordHash());
        ps.setString(4, a.getUniversity()); ps.setString(5, a.getMajor()); ps.setString(6, a.getEducationLevel());
        ps.setString(7, a.getSkills()); ps.setString(8, a.getInterests()); ps.setString(9, a.getRole());
        ps.setString(10, a.getPhotoPath()); ps.setTimestamp(11, Timestamp.valueOf(now));
    }
}
