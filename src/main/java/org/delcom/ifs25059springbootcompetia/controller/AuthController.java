package org.delcom.ifs25059springbootcompetia.controller;

import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.framework.auth.AuthSession;
import org.delcom.ifs25059springbootcompetia.usecase.StudentAuthUseCase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final StudentAuthUseCase auth;
    public AuthController(StudentAuthUseCase auth) { this.auth = auth; }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) { return Map.of("token", token.getToken()); }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest body, HttpServletRequest request) {
        // Duplicate email -> ConflictException (409); other validation errors -> 400 via ApiExceptionHandler.
        StudentAccount account = auth.register(body.fullName(), body.email(), body.password(), body.university(), body.major());
        AuthSession.authenticate(request, account.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(account));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        StudentAccount account = auth.authenticate(body.email(), body.password()).orElse(null);
        if (account == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Email atau password tidak sesuai."));
        }
        AuthSession.authenticate(request, account.getId());
        return ResponseEntity.ok(toResponse(account));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        StudentAccount account = auth.findById(AuthSession.accountId(session)).orElse(null);
        return account == null
                ? ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Silakan masuk terlebih dahulu."))
                : ResponseEntity.ok(toResponse(account));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@Valid @RequestBody ProfileRequest body, HttpSession session) {
        Long accountId = AuthSession.accountId(session);
        if (accountId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Sesi masuk tidak ditemukan."));
        StudentAccount updated = auth.updateProfile(accountId, body.fullName(), body.university(), body.major(),
                body.educationLevel(), body.skills(), body.interests(), body.newPassword());
        return ResponseEntity.ok(toResponse(updated));
    }

    @PutMapping("/photo")
    public ResponseEntity<?> updatePhoto(@Valid @RequestBody PhotoRequest body, HttpSession session) {
        Long accountId = AuthSession.accountId(session);
        if (accountId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Silakan masuk terlebih dahulu."));
        return ResponseEntity.ok(toResponse(auth.updatePhotoPath(accountId, body.photoPath())));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        AuthSession.logout(request);
        return ResponseEntity.ok(Map.of("message", "Berhasil keluar."));
    }

    private static AccountResponse toResponse(StudentAccount account) {
        return new AccountResponse(account.getId(), account.getFullName(), account.getEmail(),
                account.getUniversity(), account.getMajor(), account.getEducationLevel(), account.getSkills(),
                account.getInterests(), account.getRole(), account.getPhotoPath(),
                account.getCreatedAt() == null ? "" : account.getCreatedAt().toString());
    }

    public record RegisterRequest(@NotBlank @Size(max = 100) String fullName,
                                  @NotBlank @Email @Size(max = 190) String email,
                                  @NotBlank @Size(min = 8, max = 72) String password,
                                  @Size(max = 160) String university, @Size(max = 160) String major) { }
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) { }
    public record ProfileRequest(@NotBlank @Size(max = 100) String fullName,
                                 @Size(max = 160) String university, @Size(max = 160) String major,
                                 @Size(max = 80) String educationLevel, @Size(max = 1200) String skills,
                                 @Size(max = 1200) String interests, @Size(max = 72) String newPassword) { }
    public record PhotoRequest(@NotBlank @Pattern(regexp = "^/uploads/[0-9a-fA-F-]{36}\\.(jpg|png|webp|gif)$") String photoPath) { }
    public record AccountResponse(Long id, String fullName, String email, String university, String major,
                                  String educationLevel, String skills, String interests, String role,
                                  String photoPath, String createdAt) { }
}
