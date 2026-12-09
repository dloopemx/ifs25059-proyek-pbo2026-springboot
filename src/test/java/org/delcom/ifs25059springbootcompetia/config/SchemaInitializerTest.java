package org.delcom.ifs25059springbootcompetia.config;

import org.delcom.ifs25059springbootcompetia.adapter.repository.jdbc.JdbcStudentAccountRepository;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.support.FakePasswordHasher;
import org.delcom.ifs25059springbootcompetia.support.H2Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

class SchemaInitializerTest {
    private JdbcTemplate jdbc;
    private JdbcStudentAccountRepository accounts;

    @BeforeEach void setUp() {
        jdbc = H2Database.create();
        accounts = new JdbcStudentAccountRepository(jdbc);
    }

    private void init(String email, String password, String name) {
        new SchemaInitializer(jdbc, accounts, new FakePasswordHasher(), email, password, name).afterPropertiesSet();
    }

    @Test void schemaIsIdempotentAndNoAdminIsSeededWithoutRootCredentials() {
        init(null, "AdminPass123", null);
        init("   ", "AdminPass123", null);
        init("admin@del.ac.id", null, null);
        init("admin@del.ac.id", "   ", null);
        assertTrue(accounts.findAll().isEmpty());
        Integer tables = jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.tables WHERE table_name IN "
                + "('student_accounts','team_posts','team_applications','saved_recommendation_sets')", Integer.class);
        assertEquals(4, tables);
    }

    @Test void invalidRootPasswordsStopStartup() {
        assertThrows(IllegalStateException.class, () -> init("admin@del.ac.id", "short", null));
        assertThrows(IllegalStateException.class, () -> init("admin@del.ac.id", "x".repeat(73), null));
        assertThrows(IllegalStateException.class, () -> init("admin@del.ac.id", "é".repeat(37), null));
    }

    @Test void adminIsSeededOnceWithDefaultName() {
        init(" Admin@Del.ac.id ", "AdminPass123", null);
        StudentAccount admin = accounts.findByEmailIgnoreCase("admin@del.ac.id").orElseThrow();
        assertEquals("ADMIN", admin.getRole());
        assertEquals("Administrator COMPETIA", admin.getFullName());
        assertEquals("hash:AdminPass123", admin.getPasswordHash());
        init("admin@del.ac.id", "AdminPass123", "Nama Lain");
        assertEquals(1, accounts.findAll().size());
        assertEquals("Administrator COMPETIA", accounts.findAll().get(0).getFullName());
    }

    @Test void seededNameIsTrimmedAndBlankNameUsesDefault() {
        init("one@del.ac.id", "AdminPass123", "  Kepala Lab  ");
        assertEquals("Kepala Lab", accounts.findByEmailIgnoreCase("one@del.ac.id").orElseThrow().getFullName());
        init("two@del.ac.id", "AdminPass123", "   ");
        assertEquals("Administrator COMPETIA", accounts.findByEmailIgnoreCase("two@del.ac.id").orElseThrow().getFullName());
    }

    @Test void existingUserWithRootEmailIsPromotedToAdmin() {
        init("", "", "");
        StudentAccount user = new StudentAccount();
        user.setFullName("Calon Admin");
        user.setEmail("lead@del.ac.id");
        user.setPasswordHash("hash:UserPass123");
        accounts.save(user);
        init("lead@del.ac.id", "AdminPass123", "Admin");
        StudentAccount promoted = accounts.findByEmailIgnoreCase("lead@del.ac.id").orElseThrow();
        assertEquals("ADMIN", promoted.getRole());
        assertEquals("hash:UserPass123", promoted.getPasswordHash());
    }
}
