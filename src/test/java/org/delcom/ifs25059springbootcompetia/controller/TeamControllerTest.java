package org.delcom.ifs25059springbootcompetia.controller;

import jakarta.servlet.http.HttpSession;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamApplication;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import org.delcom.ifs25059springbootcompetia.support.InMemoryStudentAccountRepository;
import org.delcom.ifs25059springbootcompetia.support.InMemoryTeamApplicationRepository;
import org.delcom.ifs25059springbootcompetia.support.InMemoryTeamPostRepository;
import org.delcom.ifs25059springbootcompetia.support.TestHttp;
import org.delcom.ifs25059springbootcompetia.usecase.TeamManagementUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TeamControllerTest {
    private TeamController controller;
    private InMemoryTeamApplicationRepository applications;
    private HttpSession owner;
    private HttpSession applicant;

    @BeforeEach void setUp() {
        InMemoryStudentAccountRepository accounts = new InMemoryStudentAccountRepository();
        InMemoryTeamPostRepository teams = new InMemoryTeamPostRepository();
        applications = new InMemoryTeamApplicationRepository();
        controller = new TeamController(new TeamManagementUseCase(teams, applications, accounts));
        StudentAccount lead = accounts.add("Lead", "lead@del.ac.id", "USER");
        StudentAccount member = accounts.add("Member", "member@del.ac.id", "USER");
        owner = TestHttp.signedIn(lead.getId());
        applicant = TestHttp.signedIn(member.getId());
    }

    private static int status(ResponseEntity<?> response) { return response.getStatusCode().value(); }

    private TeamPost createTeam() {
        return (TeamPost) controller.create(new TeamController.CreateTeamRequest(
                "Tim GEMASTIK", "Membangun aplikasi AI", "Software & AI Hackathons", "Java", "UI/UX", 3), owner).getBody();
    }

    @Test void everyMutatingEndpointRequiresLogin() {
        HttpSession guest = TestHttp.anonymous();
        TeamController.CreateTeamRequest body = new TeamController.CreateTeamRequest("T", "D", "C", null, null, 2);
        assertEquals(401, status(controller.create(body, guest)));
        assertEquals(401, status(controller.update(1L, body, guest)));
        assertEquals(401, status(controller.delete(1L, guest)));
        assertEquals(401, status(controller.join(1L, null, guest)));
        assertEquals(401, status(controller.myApplications(guest)));
        assertEquals(401, status(controller.applicationsForTeam(1L, guest)));
        assertEquals(401, status(controller.decideApplication(1L, new TeamController.DecisionRequest("ACCEPTED"), guest)));
        assertEquals(401, status(controller.mine(guest)));
    }

    @Test void ownerCanCreateListUpdateAndDeleteATeam() {
        TeamPost team = createTeam();
        assertEquals("Lead", team.getOwnerName());
        assertEquals(1, controller.list().size());
        assertEquals(1, ((List<?>) controller.mine(owner).getBody()).size());
        ResponseEntity<?> updated = controller.update(team.getId(), new TeamController.CreateTeamRequest(
                "Tim GEMASTIK 2", "Deskripsi baru", "Software & AI Hackathons", "Python", "Designer", 4), owner);
        assertEquals("Tim GEMASTIK 2", ((TeamPost) updated.getBody()).getTitle());
        assertEquals(200, status(controller.delete(team.getId(), owner)));
        assertTrue(controller.list().isEmpty());
    }

    @Test void memberJoinsAndOwnerAcceptsTheRequest() {
        TeamPost team = createTeam();
        assertEquals(201, status(controller.join(team.getId(), new TeamController.JoinRequest("Saya backend"), applicant)));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> mine = (List<Map<String, Object>>) controller.myApplications(applicant).getBody();
        assertEquals(team.getId(), mine.get(0).get("teamId"));
        assertEquals("PENDING", mine.get(0).get("status"));

        @SuppressWarnings("unchecked")
        List<TeamApplication> forTeam = (List<TeamApplication>) controller.applicationsForTeam(team.getId(), owner).getBody();
        assertEquals("Saya backend", forTeam.get(0).getNote());
        TeamApplication decided = (TeamApplication) controller.decideApplication(forTeam.get(0).getId(),
                new TeamController.DecisionRequest("accepted"), owner).getBody();
        assertEquals("ACCEPTED", decided.getStatus());
        assertEquals(2, controller.list().get(0).getCurrentMembers());
    }

    @Test void joinWithoutBodyStoresEmptyNote() {
        TeamPost team = createTeam();
        assertEquals(201, status(controller.join(team.getId(), null, applicant)));
        assertEquals("", applications.findAll().get(0).getNote());
    }
}
