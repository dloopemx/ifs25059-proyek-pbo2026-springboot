package org.delcom.ifs25059springbootcompetia.adapter.repository.jdbc;

import org.delcom.ifs25059springbootcompetia.config.SchemaInitializer;
import org.delcom.ifs25059springbootcompetia.domain.entity.SavedRecommendationSet;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamApplication;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import org.delcom.ifs25059springbootcompetia.support.FakePasswordHasher;
import org.delcom.ifs25059springbootcompetia.support.H2Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

/** JDBC repositories against H2 (MODE=PostgreSQL) with the real schema from SchemaInitializer. */
class JdbcRepositoriesTest {
    private JdbcStudentAccountRepository accounts;
    private JdbcTeamPostRepository teams;
    private JdbcTeamApplicationRepository applications;
    private JdbcSavedRecommendationSetRepository savedSets;

    @BeforeEach void setUp() {
        JdbcTemplate jdbc = H2Database.create();
        accounts = new JdbcStudentAccountRepository(jdbc);
        new SchemaInitializer(jdbc, accounts, new FakePasswordHasher(), "", "", "").afterPropertiesSet();
        teams = new JdbcTeamPostRepository(jdbc);
        applications = new JdbcTeamApplicationRepository(jdbc);
        savedSets = new JdbcSavedRecommendationSetRepository(jdbc);
    }

    private StudentAccount account(String email, String role, LocalDateTime createdAt) {
        StudentAccount account = new StudentAccount();
        account.setFullName("Mahasiswa " + email);
        account.setEmail(email);
        account.setPasswordHash("hash");
        account.setUniversity("IT Del");
        account.setMajor("Informatika");
        account.setRole(role);
        account.setCreatedAt(createdAt);
        return accounts.save(account);
    }

    private TeamPost team(StudentAccount owner, String title, LocalDateTime createdAt) {
        TeamPost team = new TeamPost();
        team.setTitle(title);
        team.setDescription("Deskripsi " + title);
        team.setCategory("Software & AI Hackathons");
        team.setRequiredSkills("Java");
        team.setLookingFor("UI/UX");
        team.setMaxMembers(4);
        team.setCurrentMembers(1);
        team.setOwnerId(owner.getId());
        team.setOwnerName(owner.getFullName());
        team.setCreatedAt(createdAt);
        return teams.save(team);
    }

    @Test void studentAccountsAreInsertedQueriedUpdatedAndDeleted() {
        StudentAccount user = account("ani@del.ac.id", "   ", null);
        assertNotNull(user.getId());
        assertNotNull(user.getCreatedAt());
        assertEquals("USER", user.getRole());
        StudentAccount admin = account("admin@del.ac.id", "ADMIN", LocalDateTime.now().minusDays(1));

        assertEquals("ani@del.ac.id", accounts.findById(user.getId()).orElseThrow().getEmail());
        assertTrue(accounts.findById(999L).isEmpty());
        assertTrue(accounts.findByEmailIgnoreCase("ANI@DEL.AC.ID").isPresent());
        assertTrue(accounts.existsByEmailIgnoreCase("Admin@Del.ac.id"));
        assertFalse(accounts.existsByEmailIgnoreCase("nobody@del.ac.id"));
        assertEquals(user.getId(), accounts.findAll().get(0).getId());

        user.setFullName("Ani Updated");
        user.setPhotoPath("/uploads/123e4567-e89b-12d3-a456-426614174000.png");
        accounts.save(user);
        StudentAccount reloaded = accounts.findById(user.getId()).orElseThrow();
        assertEquals("Ani Updated", reloaded.getFullName());
        assertEquals("/uploads/123e4567-e89b-12d3-a456-426614174000.png", reloaded.getPhotoPath());
        assertEquals("ADMIN", accounts.findById(admin.getId()).orElseThrow().getRole());

        assertTrue(accounts.deleteById(admin.getId()));
        assertFalse(accounts.deleteById(admin.getId()));
    }

    @Test void teamPostsAreOrderedNewestFirstAndFilteredByOwner() {
        StudentAccount owner = account("owner@del.ac.id", "USER", null);
        StudentAccount other = account("other@del.ac.id", "USER", null);
        TeamPost older = team(owner, "Tim Lama", LocalDateTime.now().minusDays(2).truncatedTo(ChronoUnit.SECONDS));
        TeamPost newer = team(other, "Tim Baru", null);

        assertEquals("Tim Baru", teams.findAll().get(0).getTitle());
        assertEquals("Tim Lama", teams.findAllByOrderByCreatedAtDesc().get(1).getTitle());
        assertEquals(1, teams.findByOwnerIdOrderByCreatedAtDesc(owner.getId()).size());
        assertEquals(older.getCreatedAt(), teams.findById(older.getId()).orElseThrow().getCreatedAt());

        newer.setCurrentMembers(2);
        newer.setTitle("Tim Baru Revisi");
        teams.save(newer);
        TeamPost reloaded = teams.findById(newer.getId()).orElseThrow();
        assertEquals(2, reloaded.getCurrentMembers());
        assertEquals("Tim Baru Revisi", reloaded.getTitle());

        assertTrue(teams.deleteById(older.getId()));
        assertFalse(teams.deleteById(older.getId()));
        assertTrue(teams.findById(older.getId()).isEmpty());
    }

    @Test void teamApplicationsDefaultToPendingAndCanBeDecided() {
        StudentAccount owner = account("lead@del.ac.id", "USER", null);
        StudentAccount applicant = account("join@del.ac.id", "USER", null);
        StudentAccount another = account("join2@del.ac.id", "USER", null);
        TeamPost team = team(owner, "Tim AI", null);

        TeamApplication first = new TeamApplication();
        first.setTeamId(team.getId()); first.setApplicantId(applicant.getId()); first.setApplicantName("Join");
        first.setNote("Saya bisa backend"); first.setStatus(null);
        applications.save(first);
        assertEquals("PENDING", first.getStatus());
        assertNotNull(first.getId());

        TeamApplication second = new TeamApplication();
        second.setTeamId(team.getId()); second.setApplicantId(another.getId()); second.setApplicantName("Join2");
        second.setStatus("  "); second.setCreatedAt(LocalDateTime.now().minusHours(1));
        applications.save(second);
        assertEquals("PENDING", second.getStatus());

        assertTrue(applications.existsByTeamIdAndApplicantId(team.getId(), applicant.getId()));
        assertFalse(applications.existsByTeamIdAndApplicantId(team.getId(), owner.getId()));
        assertEquals(1, applications.findByApplicantIdOrderByCreatedAtDesc(applicant.getId()).size());
        assertEquals(2, applications.findByTeamIdOrderByCreatedAtDesc(team.getId()).size());
        assertEquals(2, applications.findAll().size());

        first.setStatus("ACCEPTED");
        applications.save(first);
        assertEquals("ACCEPTED", applications.findById(first.getId()).orElseThrow().getStatus());
        assertTrue(applications.findById(999L).isEmpty());
        assertTrue(applications.deleteById(second.getId()));
        assertFalse(applications.deleteById(second.getId()));
    }

    @Test void savedRecommendationSetsBelongToTheirAccount() {
        StudentAccount owner = account("saver@del.ac.id", "USER", null);
        SavedRecommendationSet first = new SavedRecommendationSet();
        first.setAccountId(owner.getId());
        first.setRecommendationsJson("{\"recommendations\":[]}");
        savedSets.save(first);
        assertNotNull(first.getId());
        assertNotNull(first.getSavedAt());

        SavedRecommendationSet second = new SavedRecommendationSet();
        second.setAccountId(owner.getId());
        second.setRecommendationsJson("{\"recommendations\":[1]}");
        second.setSavedAt(LocalDateTime.now().plusMinutes(5));
        savedSets.save(second);

        assertEquals(second.getId(), savedSets.findByAccountIdOrderBySavedAtDesc(owner.getId()).get(0).getId());
        assertEquals(2, savedSets.findAll().size());
        second.setRecommendationsJson("{\"recommendations\":[2]}");
        savedSets.save(second);
        assertEquals("{\"recommendations\":[2]}", savedSets.findById(second.getId()).orElseThrow().getRecommendationsJson());
        assertTrue(savedSets.deleteById(first.getId()));
        assertFalse(savedSets.deleteById(first.getId()));
    }
}
