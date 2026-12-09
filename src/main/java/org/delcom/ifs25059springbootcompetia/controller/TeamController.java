package org.delcom.ifs25059springbootcompetia.controller;

import org.delcom.ifs25059springbootcompetia.domain.entity.TeamApplication;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import org.delcom.ifs25059springbootcompetia.framework.auth.AuthSession;
import org.delcom.ifs25059springbootcompetia.usecase.TeamManagementUseCase;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teams")
public class TeamController {
    private final TeamManagementUseCase teamManagement;

    public TeamController(TeamManagementUseCase teamManagement) {
        this.teamManagement = teamManagement;
    }

    @GetMapping
    public List<TeamPost> list() {
        return teamManagement.listTeams();
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateTeamRequest body, HttpSession session) {
        Long ownerId = AuthSession.accountId(session);
        if (ownerId == null) return unauthorized();
        TeamPost team = teamManagement.createTeam(ownerId, body.title(), body.description(), body.category(),
                body.requiredSkills(), body.lookingFor(), body.maxMembers());
        return ResponseEntity.status(HttpStatus.CREATED).body(team);
    }

    @PutMapping("/{teamId}")
    public ResponseEntity<?> update(@PathVariable Long teamId, @Valid @RequestBody CreateTeamRequest body, HttpSession session) {
        Long ownerId = AuthSession.accountId(session);
        if (ownerId == null) return unauthorized();
        TeamPost updated = teamManagement.updateTeam(ownerId, teamId, body.title(), body.description(), body.category(),
                body.requiredSkills(), body.lookingFor(), body.maxMembers());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{teamId}")
    public ResponseEntity<?> delete(@PathVariable Long teamId, HttpSession session) {
        Long ownerId = AuthSession.accountId(session);
        if (ownerId == null) return unauthorized();
        teamManagement.deleteTeam(ownerId, teamId);
        return ResponseEntity.ok(Map.of("message", "Posting tim berhasil dihapus."));
    }

    @PostMapping("/{teamId}/join")
    public ResponseEntity<?> join(@PathVariable Long teamId, @RequestBody(required = false) JoinRequest body, HttpSession session) {
        Long applicantId = AuthSession.accountId(session);
        if (applicantId == null) return unauthorized();
        teamManagement.requestToJoin(applicantId, teamId, body == null ? "" : body.note());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Permintaan bergabung berhasil dikirim."));
    }

    @GetMapping("/my-applications")
    public ResponseEntity<?> myApplications(HttpSession session) {
        Long applicantId = AuthSession.accountId(session);
        if (applicantId == null) return unauthorized();
        List<Map<String, Object>> result = teamManagement.listMyApplications(applicantId).stream()
                .map(item -> Map.<String, Object>of("teamId", item.getTeamId(), "status", item.getStatus()))
                .toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{teamId}/applications")
    public ResponseEntity<?> applicationsForTeam(@PathVariable Long teamId, HttpSession session) {
        Long ownerId = AuthSession.accountId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(teamManagement.listApplicationsForTeam(ownerId, teamId));
    }

    @Transactional
    @PutMapping("/applications/{applicationId}/decision")
    public ResponseEntity<?> decideApplication(@PathVariable Long applicationId,
            @Valid @RequestBody DecisionRequest body, HttpSession session) {
        Long ownerId = AuthSession.accountId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(teamManagement.decideApplication(ownerId, applicationId, body.status()));
    }

    @GetMapping("/mine")
    public ResponseEntity<?> mine(HttpSession session) {
        Long ownerId = AuthSession.accountId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(teamManagement.listMyTeams(ownerId));
    }

    private static ResponseEntity<Map<String, String>> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Silakan masuk untuk menggunakan fitur ini."));
    }

    public record CreateTeamRequest(
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 1200) String description,
            @NotBlank @Size(max = 100) String category,
            @Size(max = 500) String requiredSkills,
            @Size(max = 500) String lookingFor,
            @NotNull @Min(2) @Max(10) Integer maxMembers) { }
    public record JoinRequest(@Size(max = 500) String note) { }
    public record DecisionRequest(@NotBlank String status) { }
}
