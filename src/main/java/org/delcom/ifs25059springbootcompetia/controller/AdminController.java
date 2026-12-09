package org.delcom.ifs25059springbootcompetia.controller;

import jakarta.servlet.http.HttpSession;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamApplicationRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamPostRepository;
import org.delcom.ifs25059springbootcompetia.framework.auth.AuthSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Read-only administration API: accounts, team posts and join-request activity of all users. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final StudentAccountRepository accounts;
    private final TeamPostRepository teams;
    private final TeamApplicationRepository applications;

    public AdminController(StudentAccountRepository accounts, TeamPostRepository teams,
                           TeamApplicationRepository applications) {
        this.accounts = accounts;
        this.teams = teams;
        this.applications = applications;
    }

    @GetMapping("/users")
    public ResponseEntity<?> users(HttpSession session) {
        if (!isAdmin(session)) return forbidden();
        List<Map<String, Object>> result = accounts.findAll().stream().map(AdminController::toUserRow).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/teams")
    public ResponseEntity<?> teams(HttpSession session) {
        if (!isAdmin(session)) return forbidden();
        return ResponseEntity.ok(teams.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/applications")
    public ResponseEntity<?> applications(HttpSession session) {
        if (!isAdmin(session)) return forbidden();
        return ResponseEntity.ok(applications.findAll());
    }

    private static Map<String, Object> toUserRow(StudentAccount account) {
        return Map.of("id", account.getId(), "fullName", account.getFullName(), "email", account.getEmail(),
                "role", account.getRole(), "university", nullToEmpty(account.getUniversity()),
                "major", nullToEmpty(account.getMajor()), "createdAt", account.getCreatedAt().toString());
    }

    private static String nullToEmpty(String value) { return value == null ? "" : value; }

    private boolean isAdmin(HttpSession session) {
        Long id = AuthSession.accountId(session);
        return id != null && accounts.findById(id).map(account -> "ADMIN".equalsIgnoreCase(account.getRole())).orElse(false);
    }

    private static ResponseEntity<Map<String, String>> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Fitur ini hanya dapat diakses oleh ADMIN."));
    }
}
