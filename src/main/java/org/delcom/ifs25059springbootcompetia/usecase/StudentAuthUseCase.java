package org.delcom.ifs25059springbootcompetia.usecase;

import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.exception.ConflictException;
import org.delcom.ifs25059springbootcompetia.domain.exception.DomainException;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;
import org.delcom.ifs25059springbootcompetia.domain.port.PasswordHasher;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;

import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/** Application use cases for registration, login, profile editing, and account lookup. */
public final class StudentAuthUseCase {
    private final StudentAccountRepository accounts;
    private final PasswordHasher passwordHasher;

    public StudentAuthUseCase(StudentAccountRepository accounts, PasswordHasher passwordHasher) {
        this.accounts = accounts;
        this.passwordHasher = passwordHasher;
    }

    public StudentAccount register(String fullName, String email, String password, String university, String major) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        String validatedName = require(fullName, "Nama lengkap wajib diisi.");
        if (normalizedEmail.isBlank()) throw new ValidationException("Email wajib diisi.");
        validatePassword(password);
        if (accounts.existsByEmailIgnoreCase(normalizedEmail)) throw new ConflictException("Email sudah terdaftar. Silakan masuk.");
        StudentAccount account = new StudentAccount();
        account.setFullName(validatedName);
        account.setEmail(normalizedEmail);
        account.setPasswordHash(passwordHasher.hash(password));
        account.setUniversity(clean(university));
        account.setMajor(clean(major));
        account.setEducationLevel("Undergraduate (S1 / D4)");
        account.setRole("USER");
        account.setCreatedAt(LocalDateTime.now());
        return accounts.save(account);
    }

    public Optional<StudentAccount> authenticate(String email, String password) {
        if (email == null || password == null) return Optional.empty();
        return accounts.findByEmailIgnoreCase(email.trim().toLowerCase())
                .filter(account -> passwordHasher.matches(password, account.getPasswordHash()));
    }

    public Optional<StudentAccount> findById(Long id) {
        return id == null ? Optional.empty() : accounts.findById(id);
    }

    public StudentAccount updateProfile(Long id, String fullName, String university, String major,
                                        String educationLevel, String skills, String interests, String newPassword) {
        StudentAccount account = findById(id).orElseThrow(() -> new DomainException("Sesi masuk tidak ditemukan."));
        account.setFullName(require(fullName, "Nama lengkap wajib diisi."));
        account.setUniversity(clean(university));
        account.setMajor(clean(major));
        account.setEducationLevel(clean(educationLevel));
        account.setSkills(clean(skills));
        account.setInterests(clean(interests));
        if (newPassword != null && !newPassword.isBlank()) {
            validatePassword(newPassword);
            account.setPasswordHash(passwordHasher.hash(newPassword));
        }
        return accounts.save(account);
    }

    public StudentAccount updatePhotoPath(Long id, String photoPath) {
        if (photoPath == null || !photoPath.matches("^/uploads/[0-9a-fA-F-]{36}\\.(jpg|png|webp|gif)$")) {
            throw new ValidationException("Lokasi foto profil tidak valid.");
        }
        StudentAccount account = findById(id).orElseThrow(() -> new DomainException("Akun tidak ditemukan."));
        account.setPhotoPath(photoPath);
        return accounts.save(account);
    }

    public java.util.List<StudentAccount> listAccounts() { return accounts.findAll(); }

    private static String clean(String value) { return value == null ? "" : value.trim(); }
    private static String require(String value, String message) {
        String cleaned = clean(value); if (cleaned.isEmpty()) throw new ValidationException(message); return cleaned;
    }
    private static void validatePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new ValidationException("Password harus terdiri dari minimal 8 karakter.");
        }
        if (password.length() > 72 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ValidationException("Password tidak boleh melebihi batas 72 byte untuk BCrypt.");
        }
    }
}
