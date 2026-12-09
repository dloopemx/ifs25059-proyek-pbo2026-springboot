package org.delcom.ifs25059springbootcompetia.controller;

import org.delcom.ifs25059springbootcompetia.adapter.storage.LocalFileStorage;
import org.delcom.ifs25059springbootcompetia.domain.entity.RecommendationResponse;
import org.delcom.ifs25059springbootcompetia.domain.entity.SavedRecommendationSet;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentProfile;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamApplication;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import org.delcom.ifs25059springbootcompetia.domain.exception.DomainException;
import org.delcom.ifs25059springbootcompetia.support.FakeMultipartFile;
import org.delcom.ifs25059springbootcompetia.support.InMemorySavedRecommendationSetRepository;
import org.delcom.ifs25059springbootcompetia.support.InMemoryStudentAccountRepository;
import org.delcom.ifs25059springbootcompetia.support.InMemoryTeamApplicationRepository;
import org.delcom.ifs25059springbootcompetia.support.InMemoryTeamPostRepository;
import org.delcom.ifs25059springbootcompetia.support.TestHttp;
import org.delcom.ifs25059springbootcompetia.usecase.ChatAssistantUseCase;
import org.delcom.ifs25059springbootcompetia.usecase.RecommendCompetitionsUseCase;
import org.delcom.ifs25059springbootcompetia.usecase.SaveRecommendationsUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OtherControllersTest {

    private static int status(ResponseEntity<?> response) { return response.getStatusCode().value(); }

    @Test void recommendationEndpointsPreviewThenSaveForSignedInUser() {
        InMemoryStudentAccountRepository accounts = new InMemoryStudentAccountRepository();
        StudentAccount account = accounts.add("Ani", "ani@del.ac.id", "USER");
        RecommendationResponse canned = new RecommendationResponse("TEST", "prompt", List.of());
        RecommendationController controller = new RecommendationController(
                new RecommendCompetitionsUseCase(profile -> canned),
                new SaveRecommendationsUseCase(accounts, new InMemorySavedRecommendationSetRepository()));

        assertEquals("UP", controller.health().getBody().get("status"));
        assertSame(canned, controller.matchCompetitions(new StudentProfile()).join().getBody());

        RecommendationController.SaveRequest request = new RecommendationController.SaveRequest("{\"recommendations\":[]}");
        assertEquals(401, status(controller.saveRecommendations(request, TestHttp.anonymous())));
        assertEquals(401, status(controller.savedRecommendations(TestHttp.anonymous())));
        ResponseEntity<?> saved = controller.saveRecommendations(request, TestHttp.signedIn(account.getId()));
        assertEquals(201, status(saved));
        assertEquals(1L, ((Map<?, ?>) saved.getBody()).get("id"));
        @SuppressWarnings("unchecked")
        List<SavedRecommendationSet> history = (List<SavedRecommendationSet>) controller.savedRecommendations(
                TestHttp.signedIn(account.getId())).getBody();
        assertEquals(1, history.size());
    }

    @Test void assistantDelegatesToUseCase() {
        AssistantController controller = new AssistantController(new ChatAssistantUseCase(message -> Map.of("reply", "echo " + message)));
        assertEquals("echo halo", controller.chat(new AssistantController.ChatRequest(" halo ")).get("reply"));
    }

    @Test void fileUploadChecksSessionSizeAndReadability() throws Exception {
        FileController controller = new FileController(new LocalFileStorage(Files.createTempDirectory("competia-files").toString()));
        FakeMultipartFile png = new FakeMultipartFile("foto.png", "image/png", new byte[] {1, 2});
        assertEquals(401, status(controller.upload(png, TestHttp.anonymous())));
        assertEquals(400, status(controller.upload(new FakeMultipartFile("a.png", "image/png", new byte[0]), TestHttp.signedIn(1L))));
        assertEquals(400, status(controller.upload(new FakeMultipartFile("a.png", "image/png", new byte[] {1},
                FileController.MAX_BYTES + 1, false), TestHttp.signedIn(1L))));
        assertEquals(400, status(controller.upload(new FakeMultipartFile("a.png", "image/png", new byte[] {1}, 1, true), TestHttp.signedIn(1L))));
        ResponseEntity<?> created = controller.upload(png, TestHttp.signedIn(1L));
        assertEquals(201, status(created));
        assertTrue(((Map<?, ?>) created.getBody()).get("path").toString().startsWith("/uploads/"));
        assertThrows(DomainException.class, () -> controller.upload(
                new FakeMultipartFile("a.pdf", "application/pdf", new byte[] {1}), TestHttp.signedIn(1L)));
    }

    @Test void adminEndpointsAreReadOnlyAndAdminOnly() {
        InMemoryStudentAccountRepository accounts = new InMemoryStudentAccountRepository();
        InMemoryTeamPostRepository teams = new InMemoryTeamPostRepository();
        InMemoryTeamApplicationRepository applications = new InMemoryTeamApplicationRepository();
        StudentAccount admin = accounts.add("Admin", "admin@del.ac.id", "ADMIN");
        admin.setCreatedAt(LocalDateTime.now());
        admin.setUniversity("IT Del");
        admin.setMajor("Informatika");
        StudentAccount user = accounts.add("User", "user@del.ac.id", "USER");
        user.setCreatedAt(LocalDateTime.now());
        TeamPost team = new TeamPost();
        team.setTitle("Tim"); team.setOwnerId(user.getId());
        teams.save(team);
        TeamApplication application = new TeamApplication();
        application.setTeamId(team.getId()); application.setApplicantId(admin.getId());
        applications.save(application);
        AdminController controller = new AdminController(accounts, teams, applications);

        for (var session : List.of(TestHttp.anonymous(), TestHttp.signedIn(999L), TestHttp.signedIn(user.getId()))) {
            assertEquals(403, status(controller.users(session)));
            assertEquals(403, status(controller.teams(session)));
            assertEquals(403, status(controller.applications(session)));
        }
        var adminSession = TestHttp.signedIn(admin.getId());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> users = (List<Map<String, Object>>) controller.users(adminSession).getBody();
        assertEquals("IT Del", users.get(0).get("university"));
        assertEquals("", users.get(1).get("major"));
        assertEquals(1, ((List<?>) controller.teams(adminSession).getBody()).size());
        assertEquals(1, ((List<?>) controller.applications(adminSession).getBody()).size());
    }
}
