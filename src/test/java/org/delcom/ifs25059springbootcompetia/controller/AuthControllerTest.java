package org.delcom.ifs25059springbootcompetia.controller;

import jakarta.servlet.http.HttpSession;
import org.delcom.ifs25059springbootcompetia.controller.AuthController.AccountResponse;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.exception.ConflictException;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;
import org.delcom.ifs25059springbootcompetia.support.FakePasswordHasher;
import org.delcom.ifs25059springbootcompetia.support.InMemoryStudentAccountRepository;
import org.delcom.ifs25059springbootcompetia.support.TestHttp;
import org.delcom.ifs25059springbootcompetia.usecase.StudentAuthUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.DefaultCsrfToken;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuthControllerTest {
    private InMemoryStudentAccountRepository accounts;
    private AuthController controller;

    @BeforeEach void setUp() {
        accounts = new InMemoryStudentAccountRepository();
        controller = new AuthController(new StudentAuthUseCase(accounts, new FakePasswordHasher()));
    }

    private static int status(ResponseEntity<?> response) { return response.getStatusCode().value(); }

    @SuppressWarnings("unchecked")
    private static String message(ResponseEntity<?> response) { return ((Map<String, String>) response.getBody()).get("message"); }

    @Test void csrfEndpointReturnsTheToken() {
        assertEquals("abc", controller.csrf(new DefaultCsrfToken("X-XSRF-TOKEN", "_csrf", "abc")).get("token"));
    }

    @Test void registerCreatesUserSessionAndReturnsAccount() {
        TestHttp.FakeRequest request = new TestHttp.FakeRequest();
        ResponseEntity<?> response = controller.register(new AuthController.RegisterRequest(
                "Ani", "Ani@Del.ac.id", "Password123", "IT Del", "Informatika"), request.asRequest());
        assertEquals(201, status(response));
        AccountResponse body = (AccountResponse) response.getBody();
        assertEquals("ani@del.ac.id", body.email());
        assertEquals("USER", body.role());
        assertEquals("Ani", body.fullName());
        assertEquals("IT Del", body.university());
        assertEquals("Informatika", body.major());
        assertEquals("Undergraduate (S1 / D4)", body.educationLevel());
        assertNull(body.skills());
        assertNull(body.interests());
        assertNull(body.photoPath());
        assertFalse(body.createdAt().isEmpty());
        assertEquals(body.id(), request.session().get("COMPETIA_ACCOUNT_ID"));
    }

    @Test void registerDuplicateEmailIsConflict() {
        accounts.add("Ani", "ani@del.ac.id", "USER");
        assertThrows(ConflictException.class, () -> controller.register(new AuthController.RegisterRequest(
                "Ani", "ani@del.ac.id", "Password123", null, null), new TestHttp.FakeRequest().asRequest()));
    }

    @Test void loginRotatesSessionAndRejectsWrongPassword() {
        accounts.add("Ani", "ani@del.ac.id", "USER");
        TestHttp.FakeRequest request = new TestHttp.FakeRequest();
        HttpSession before = request.asRequest().getSession(true);
        String oldId = request.session().getId();
        ResponseEntity<?> ok = controller.login(new AuthController.LoginRequest("ani@del.ac.id", "password123"), request.asRequest());
        assertEquals(200, status(ok));
        assertNotEquals(oldId, request.session().getId());
        assertEquals(1L, before.getAttribute("COMPETIA_ACCOUNT_ID"));
        ResponseEntity<?> wrong = controller.login(new AuthController.LoginRequest("ani@del.ac.id", "salah123"), new TestHttp.FakeRequest().asRequest());
        assertEquals(401, status(wrong));
        assertEquals("Email atau password tidak sesuai.", message(wrong));
    }

    @Test void meReturnsCurrentAccountOrUnauthorized() {
        StudentAccount account = accounts.add("Ani", "ani@del.ac.id", "ADMIN");
        ResponseEntity<?> me = controller.me(TestHttp.signedIn(account.getId()));
        assertEquals(200, status(me));
        AccountResponse body = (AccountResponse) me.getBody();
        assertEquals("ADMIN", body.role());
        assertEquals("", body.createdAt());
        account.setCreatedAt(LocalDateTime.of(2026, 12, 1, 8, 0));
        assertEquals("2026-12-01T08:00", ((AccountResponse) controller.me(TestHttp.signedIn(account.getId())).getBody()).createdAt());
        assertEquals(401, status(controller.me(TestHttp.anonymous())));
        assertEquals(401, status(controller.me(null)));
    }

    @Test void profileUpdateRequiresSessionAndValidatesPassword() {
        AuthController.ProfileRequest request = new AuthController.ProfileRequest("Ani Baru", "IT Del", "SI", "S1", "Java", "AI", "PasswordBaru1");
        assertEquals(401, status(controller.updateProfile(request, TestHttp.anonymous())));
        StudentAccount account = accounts.add("Ani", "ani@del.ac.id", "USER");
        ResponseEntity<?> response = controller.updateProfile(request, TestHttp.signedIn(account.getId()));
        assertEquals(200, status(response));
        assertEquals("Ani Baru", ((AccountResponse) response.getBody()).fullName());
        assertEquals("hash:PasswordBaru1", account.getPasswordHash());
        assertThrows(ValidationException.class, () -> controller.updateProfile(
                new AuthController.ProfileRequest("Ani", "", "", "", "", "", "pendek"), TestHttp.signedIn(account.getId())));
    }

    @Test void photoUpdateRequiresSessionAndValidPath() {
        String path = "/uploads/123e4567-e89b-12d3-a456-426614174000.webp";
        assertEquals(401, status(controller.updatePhoto(new AuthController.PhotoRequest(path), TestHttp.anonymous())));
        StudentAccount account = accounts.add("Ani", "ani@del.ac.id", "USER");
        ResponseEntity<?> response = controller.updatePhoto(new AuthController.PhotoRequest(path), TestHttp.signedIn(account.getId()));
        assertEquals(path, ((AccountResponse) response.getBody()).photoPath());
        assertThrows(ValidationException.class, () -> controller.updatePhoto(
                new AuthController.PhotoRequest("/etc/passwd"), TestHttp.signedIn(account.getId())));
    }

    @Test void logoutInvalidatesSessionAndMarksLoggedOut() {
        TestHttp.FakeRequest request = new TestHttp.FakeRequest();
        request.asRequest().getSession(true).setAttribute("COMPETIA_ACCOUNT_ID", 1L);
        TestHttp.FakeSession old = request.session();
        ResponseEntity<?> response = controller.logout(request.asRequest());
        assertEquals(200, status(response));
        assertTrue(old.isInvalidated());
        assertEquals(Boolean.TRUE, request.session().get("COMPETIA_LOGGED_OUT"));
        assertNull(request.session().get("COMPETIA_ACCOUNT_ID"));
    }
}
