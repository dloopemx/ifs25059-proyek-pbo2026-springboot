package org.delcom.ifs25059springbootcompetia.usecase;

import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamApplication;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import org.delcom.ifs25059springbootcompetia.domain.exception.AuthorizationException;
import org.delcom.ifs25059springbootcompetia.domain.exception.EntityNotFoundException;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamApplicationRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamPostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TeamManagementUseCaseTest {
    private TeamPostRepository teams;
    private TeamApplicationRepository applications;
    private StudentAccountRepository accounts;
    private TeamManagementUseCase useCase;

    @BeforeEach void setUp() {
        teams = mock(TeamPostRepository.class);
        applications = mock(TeamApplicationRepository.class);
        accounts = mock(StudentAccountRepository.class);
        useCase = new TeamManagementUseCase(teams, applications, accounts);
    }

    private StudentAccount account(long id, String name) {
        StudentAccount account = new StudentAccount();
        account.setId(id); account.setFullName(name);
        return account;
    }
    private TeamPost team(long id, long ownerId, int members, int maxMembers) {
        TeamPost team = new TeamPost();
        team.setId(id); team.setOwnerId(ownerId); team.setCurrentMembers(members); team.setMaxMembers(maxMembers);
        return team;
    }
    private TeamApplication application(long id, long teamId, String status) {
        TeamApplication app = new TeamApplication();
        app.setId(id); app.setTeamId(teamId); app.setStatus(status);
        return app;
    }

    @Test void listTeamsDelegatesToRepository() {
        List<TeamPost> expected = List.of(team(1, 1, 1, 3));
        when(teams.findAllByOrderByCreatedAtDesc()).thenReturn(expected);
        assertSame(expected, useCase.listTeams());
    }

    @Test void createTeamStoresValidatedTrimmedData() {
        when(accounts.findById(10L)).thenReturn(Optional.of(account(10, "Owner")));
        when(teams.save(any(TeamPost.class))).thenAnswer(invocation -> invocation.getArgument(0));
        TeamPost created = useCase.createTeam(10L, "  AI Team ", "  Description ", "  Hackathon ", null, "  Designer ", 4);
        assertEquals("AI Team", created.getTitle());
        assertEquals("Description", created.getDescription());
        assertEquals("Hackathon", created.getCategory());
        assertEquals("", created.getRequiredSkills());
        assertEquals("Designer", created.getLookingFor());
        assertEquals(1, created.getCurrentMembers());
        assertEquals(4, created.getMaxMembers());
        assertEquals(10L, created.getOwnerId());
        assertEquals("Owner", created.getOwnerName());
        verify(teams).save(created);
    }

    @Test void createTeamRejectsUnknownOwnerAndInvalidFields() {
        assertThrows(EntityNotFoundException.class, () -> useCase.createTeam(null, "x", "y", "z", "", "", 3));
        when(accounts.findById(19L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> useCase.createTeam(19L, "x", "y", "z", "", "", 3));
        when(accounts.findById(20L)).thenReturn(Optional.of(account(20, "Owner")));
        assertThrows(ValidationException.class, () -> useCase.createTeam(20L, " ", "y", "z", "", "", 3));
        assertThrows(ValidationException.class, () -> useCase.createTeam(20L, "x", null, "z", "", "", 3));
        assertThrows(ValidationException.class, () -> useCase.createTeam(20L, "x", "y", "  ", "", "", 3));
        assertThrows(ValidationException.class, () -> useCase.createTeam(20L, "x", "y", "z", "", "", null));
        assertThrows(ValidationException.class, () -> useCase.createTeam(20L, "x", "y", "z", "", "", 1));
        assertThrows(ValidationException.class, () -> useCase.createTeam(20L, "x", "y", "z", "", "", 11));
        assertThrows(ValidationException.class, () -> useCase.createTeam(20L, "x".repeat(121), "y", "z", "", "", 3));
        verify(teams, never()).save(any());
    }

    @Test void updateTeamChangesOnlyTheOwnedPostAndKeepsMemberCapacityValid() {
        StudentAccount owner = account(10, "Owner");
        TeamPost existing = team(50, 10, 3, 5);
        existing.setTitle("Old title");
        when(accounts.findById(10L)).thenReturn(Optional.of(owner));
        when(teams.findById(50L)).thenReturn(Optional.of(existing));
        when(teams.save(existing)).thenReturn(existing);

        TeamPost updated = useCase.updateTeam(10L, 50L, "  New title ", " New description ", " Hackathon ", null, " Designer ", 4);
        assertSame(existing, updated);
        assertEquals("New title", existing.getTitle());
        assertEquals("New description", existing.getDescription());
        assertEquals("Hackathon", existing.getCategory());
        assertEquals("", existing.getRequiredSkills());
        assertEquals("Designer", existing.getLookingFor());
        assertEquals(3, existing.getCurrentMembers());
        assertEquals(4, existing.getMaxMembers());
        verify(teams).save(existing);
    }

    @Test void updateTeamRejectsMissingAccountOrTeamWrongOwnerAndInvalidValues() {
        assertThrows(EntityNotFoundException.class, () -> useCase.updateTeam(null, 50L, "a", "b", "c", "", "", 3));
        when(accounts.findById(10L)).thenReturn(Optional.of(account(10, "Owner")));
        when(teams.findById(51L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> useCase.updateTeam(10L, 51L, "a", "b", "c", "", "", 3));
        when(teams.findById(52L)).thenReturn(Optional.of(team(52, 11, 1, 3)));
        assertThrows(AuthorizationException.class, () -> useCase.updateTeam(10L, 52L, "a", "b", "c", "", "", 3));
        TeamPost owned = team(53, 10, 4, 5);
        when(teams.findById(53L)).thenReturn(Optional.of(owned));
        assertThrows(ValidationException.class, () -> useCase.updateTeam(10L, 53L, "a", "b", "c", "", "", null));
        assertThrows(ValidationException.class, () -> useCase.updateTeam(10L, 53L, "a", "b", "c", "", "", 1));
        assertThrows(ValidationException.class, () -> useCase.updateTeam(10L, 53L, "a", "b", "c", "", "", 11));
        assertThrows(ValidationException.class, () -> useCase.updateTeam(10L, 53L, "a", "b", "c", "", "", 3));
        assertThrows(ValidationException.class, () -> useCase.updateTeam(10L, 53L, " ", "b", "c", "", "", 5));
        assertThrows(ValidationException.class, () -> useCase.updateTeam(10L, 53L, "a", " ", "c", "", "", 5));
        assertThrows(ValidationException.class, () -> useCase.updateTeam(10L, 53L, "a", "b", " ", "", "", 5));
        verify(teams, never()).save(any());
    }

    @Test void deleteTeamRequiresItsOwnerAndChecksDeleteResult() {
        when(accounts.findById(1L)).thenReturn(Optional.of(account(1, "Owner")));
        TeamPost owned = team(60, 1, 1, 3);
        when(teams.findById(60L)).thenReturn(Optional.of(owned));
        when(teams.deleteById(60L)).thenReturn(true);
        assertDoesNotThrow(() -> useCase.deleteTeam(1L, 60L));
        verify(teams).deleteById(60L);

        when(teams.findById(61L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> useCase.deleteTeam(1L, 61L));
        when(teams.findById(62L)).thenReturn(Optional.of(team(62, 2, 1, 3)));
        assertThrows(AuthorizationException.class, () -> useCase.deleteTeam(1L, 62L));
        when(teams.findById(63L)).thenReturn(Optional.of(team(63, 1, 1, 3)));
        when(teams.deleteById(63L)).thenReturn(false);
        assertThrows(EntityNotFoundException.class, () -> useCase.deleteTeam(1L, 63L));
    }

    @Test void requestToJoinSavesAValidApplication() {
        when(accounts.findById(2L)).thenReturn(Optional.of(account(2, "Applicant")));
        when(teams.findById(8L)).thenReturn(Optional.of(team(8, 1, 2, 4)));
        when(applications.existsByTeamIdAndApplicantId(8L, 2L)).thenReturn(false);
        when(applications.save(any(TeamApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));
        TeamApplication result = useCase.requestToJoin(2L, 8L, "  I can build APIs  ");
        assertEquals(8L, result.getTeamId());
        assertEquals(2L, result.getApplicantId());
        assertEquals("Applicant", result.getApplicantName());
        assertEquals("I can build APIs", result.getNote());
    }

    @Test void requestToJoinRejectsUnknownAccountOrTeamOwnerFullAndDuplicate() {
        assertThrows(EntityNotFoundException.class, () -> useCase.requestToJoin(null, 1L, ""));
        when(accounts.findById(1L)).thenReturn(Optional.of(account(1, "Applicant")));
        when(teams.findById(44L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> useCase.requestToJoin(1L, 44L, ""));
        when(teams.findById(45L)).thenReturn(Optional.of(team(45, 1, 1, 3)));
        assertThrows(ValidationException.class, () -> useCase.requestToJoin(1L, 45L, ""));
        when(teams.findById(46L)).thenReturn(Optional.of(team(46, 9, 3, 3)));
        assertThrows(ValidationException.class, () -> useCase.requestToJoin(1L, 46L, ""));
        when(teams.findById(47L)).thenReturn(Optional.of(team(47, 9, 1, 3)));
        when(applications.existsByTeamIdAndApplicantId(47L, 1L)).thenReturn(true);
        assertThrows(ValidationException.class, () -> useCase.requestToJoin(1L, 47L, ""));
        verify(applications, never()).save(any());
    }

    @Test void listMyApplicationsReturnsApplicantHistory() {
        StudentAccount applicant = account(5, "Applicant");
        List<TeamApplication> expected = List.of(application(1, 7, "PENDING"));
        when(accounts.findById(5L)).thenReturn(Optional.of(applicant));
        when(applications.findByApplicantIdOrderByCreatedAtDesc(5L)).thenReturn(expected);
        assertSame(expected, useCase.listMyApplications(5L));
    }

    @Test void listApplicationsForTeamChecksTeamOwner() {
        when(accounts.findById(1L)).thenReturn(Optional.of(account(1, "Owner")));
        when(teams.findById(7L)).thenReturn(Optional.of(team(7, 1, 1, 3)));
        List<TeamApplication> expected = List.of(application(1, 7, "PENDING"));
        when(applications.findByTeamIdOrderByCreatedAtDesc(7L)).thenReturn(expected);
        assertSame(expected, useCase.listApplicationsForTeam(1L, 7L));
        when(teams.findById(8L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> useCase.listApplicationsForTeam(1L, 8L));
        when(teams.findById(9L)).thenReturn(Optional.of(team(9, 2, 1, 3)));
        assertThrows(AuthorizationException.class, () -> useCase.listApplicationsForTeam(1L, 9L));
    }

    @Test void decideApplicationAcceptsPendingRequestAndIncrementsTeamSize() {
        when(accounts.findById(1L)).thenReturn(Optional.of(account(1, "Owner")));
        TeamApplication app = application(3, 7, "PENDING");
        TeamPost team = team(7, 1, 1, 3);
        when(applications.findById(3L)).thenReturn(Optional.of(app));
        when(teams.findById(7L)).thenReturn(Optional.of(team));
        when(teams.save(team)).thenReturn(team);
        when(applications.save(app)).thenReturn(app);
        assertSame(app, useCase.decideApplication(1L, 3L, " accepted "));
        assertEquals(2, team.getCurrentMembers());
        assertEquals("ACCEPTED", app.getStatus());
        verify(teams).save(team);
        verify(applications).save(app);
    }

    @Test void decideApplicationRejectsAllInvalidTransitionsAndAllowsRejection() {
        when(accounts.findById(1L)).thenReturn(Optional.of(account(1, "Owner")));
        assertThrows(EntityNotFoundException.class, () -> useCase.decideApplication(1L, 90L, "ACCEPTED"));
        when(applications.findById(10L)).thenReturn(Optional.of(application(10, 97, "PENDING")));
        when(teams.findById(97L)).thenReturn(Optional.of(team(97, 1, 1, 3)));
        assertThrows(ValidationException.class, () -> useCase.decideApplication(1L, 10L, null));
        when(applications.findById(4L)).thenReturn(Optional.of(application(4, 91, "PENDING")));
        when(teams.findById(91L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> useCase.decideApplication(1L, 4L, "ACCEPTED"));
        when(applications.findById(5L)).thenReturn(Optional.of(application(5, 92, "PENDING")));
        when(teams.findById(92L)).thenReturn(Optional.of(team(92, 2, 1, 3)));
        assertThrows(AuthorizationException.class, () -> useCase.decideApplication(1L, 5L, "ACCEPTED"));
        when(applications.findById(6L)).thenReturn(Optional.of(application(6, 93, "ACCEPTED")));
        when(teams.findById(93L)).thenReturn(Optional.of(team(93, 1, 1, 3)));
        assertThrows(ValidationException.class, () -> useCase.decideApplication(1L, 6L, "REJECTED"));
        when(applications.findById(7L)).thenReturn(Optional.of(application(7, 94, "PENDING")));
        when(teams.findById(94L)).thenReturn(Optional.of(team(94, 1, 1, 3)));
        assertThrows(ValidationException.class, () -> useCase.decideApplication(1L, 7L, "MAYBE"));
        when(applications.findById(8L)).thenReturn(Optional.of(application(8, 95, "PENDING")));
        when(teams.findById(95L)).thenReturn(Optional.of(team(95, 1, 3, 3)));
        assertThrows(ValidationException.class, () -> useCase.decideApplication(1L, 8L, "ACCEPTED"));
        TeamApplication rejected = application(9, 96, "PENDING");
        when(applications.findById(9L)).thenReturn(Optional.of(rejected));
        when(teams.findById(96L)).thenReturn(Optional.of(team(96, 1, 1, 3)));
        when(applications.save(rejected)).thenReturn(rejected);
        assertSame(rejected, useCase.decideApplication(1L, 9L, " rejected "));
        assertEquals("REJECTED", rejected.getStatus());
        verify(teams, never()).save(any());
    }

    @Test void listMyTeamsReturnsOwnerPosts() {
        when(accounts.findById(11L)).thenReturn(Optional.of(account(11, "Owner")));
        List<TeamPost> expected = List.of(team(2, 11, 1, 3));
        when(teams.findByOwnerIdOrderByCreatedAtDesc(11L)).thenReturn(expected);
        assertSame(expected, useCase.listMyTeams(11L));
    }
}
