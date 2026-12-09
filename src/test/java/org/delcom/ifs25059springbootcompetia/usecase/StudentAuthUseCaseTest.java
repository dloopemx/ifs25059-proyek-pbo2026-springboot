package org.delcom.ifs25059springbootcompetia.usecase;

import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.exception.DomainException;
import org.delcom.ifs25059springbootcompetia.domain.port.PasswordHasher;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentAuthUseCaseTest {
    @Mock StudentAccountRepository accounts;
    @Mock PasswordHasher passwordHasher;
    StudentAuthUseCase useCase;

    @BeforeEach void setUp() { useCase = new StudentAuthUseCase(accounts, passwordHasher); }

    @Test void registerCreatesUserWithBCryptHashAndDefaultRole() {
        when(accounts.existsByEmailIgnoreCase("student@example.com")).thenReturn(false);
        when(passwordHasher.hash("StrongPass123")).thenReturn("bcrypt-hash");
        when(accounts.save(any(StudentAccount.class))).thenAnswer(call -> call.getArgument(0));
        StudentAccount saved = useCase.register("Student Name", " Student@Example.com ", "StrongPass123", null, " Informatics ");
        assertEquals("student@example.com", saved.getEmail());
        assertEquals("bcrypt-hash", saved.getPasswordHash());
        assertEquals("USER", saved.getRole());
        assertEquals("", saved.getUniversity());
        assertEquals("Informatics", saved.getMajor());
        verify(accounts).save(saved);
    }

    @Test void registerRejectsDuplicateEmail() {
        when(accounts.existsByEmailIgnoreCase("same@example.com")).thenReturn(true);
        assertThrows(DomainException.class, () -> useCase.register("Student", "same@example.com", "StrongPass123", "", ""));
        verify(accounts, never()).save(any());
    }

    @Test void registerRejectsBlankFullNameAndMissingEmail() {
        assertThrows(DomainException.class, () -> useCase.register("  ", "student@example.com", "StrongPass123", null, null));
        assertThrows(DomainException.class, () -> useCase.register("Student", null, "StrongPass123", null, null));
        verifyNoInteractions(accounts, passwordHasher);
    }

    @Test void registerRejectsMissingShortAndBCryptOverlongPasswords() {
        assertThrows(DomainException.class, () -> useCase.register("Student", "student@example.com", null, null, null));
        assertThrows(DomainException.class, () -> useCase.register("Student", "student@example.com", "short", null, null));
        assertThrows(DomainException.class, () -> useCase.register("Student", "student@example.com", "x".repeat(73), null, null));
        assertThrows(DomainException.class, () -> useCase.register("Student", "student@example.com", "é".repeat(37), null, null));
        verifyNoInteractions(accounts, passwordHasher);
    }

    @Test void authenticateReturnsEmptyForNullEmailOrPassword() {
        assertTrue(useCase.authenticate(null, "password").isEmpty());
        assertTrue(useCase.authenticate("a@b.com", null).isEmpty());
        verifyNoInteractions(accounts, passwordHasher);
    }

    @Test void authenticateReturnsAccountWhenPasswordMatches() {
        StudentAccount account = new StudentAccount(); account.setPasswordHash("hash");
        when(accounts.findByEmailIgnoreCase("s@example.com")).thenReturn(Optional.of(account));
        when(passwordHasher.matches("secret", "hash")).thenReturn(true);
        assertSame(account, useCase.authenticate(" S@Example.com ", "secret").orElseThrow());
    }

    @Test void authenticateRejectsUnknownAccountAndWrongPassword() {
        when(accounts.findByEmailIgnoreCase("unknown@example.com")).thenReturn(Optional.empty());
        assertTrue(useCase.authenticate("unknown@example.com", "secret").isEmpty());
        StudentAccount account = new StudentAccount(); account.setPasswordHash("hash");
        when(accounts.findByEmailIgnoreCase("s@example.com")).thenReturn(Optional.of(account));
        when(passwordHasher.matches("wrong", "hash")).thenReturn(false);
        assertTrue(useCase.authenticate("s@example.com", "wrong").isEmpty());
    }

    @Test void findByIdHandlesNullAndKnownId() {
        assertTrue(useCase.findById(null).isEmpty());
        StudentAccount account = new StudentAccount();
        when(accounts.findById(3L)).thenReturn(Optional.of(account));
        assertSame(account, useCase.findById(3L).orElseThrow());
    }

    @Test void updateProfileUpdatesExistingAccount() {
        StudentAccount account = new StudentAccount();
        when(accounts.findById(9L)).thenReturn(Optional.of(account));
        when(accounts.save(account)).thenReturn(account);
        StudentAccount updated = useCase.updateProfile(9L, " Updated Name ", null, "CS", "S1", "Java", "AI", null);
        assertSame(account, updated);
        assertEquals("Updated Name", account.getFullName());
        assertEquals("", account.getUniversity());
        assertEquals("CS", account.getMajor());
        assertEquals("Java", account.getSkills());
        assertEquals("AI", account.getInterests());
    }

    @Test void updateProfileRejectsUnknownAccountAndBlankName() {
        when(accounts.findById(404L)).thenReturn(Optional.empty());
        assertThrows(DomainException.class, () -> useCase.updateProfile(404L, "Name", "", "", "", "", "", null));
        StudentAccount account = new StudentAccount();
        when(accounts.findById(5L)).thenReturn(Optional.of(account));
        assertThrows(DomainException.class, () -> useCase.updateProfile(5L, " ", "", "", "", "", "", null));
    }

    @Test void updateProfileChangesPasswordOnlyWhenAValidNewPasswordIsProvided() {
        StudentAccount account = new StudentAccount();
        account.setPasswordHash("old-hash");
        when(accounts.findById(22L)).thenReturn(Optional.of(account));
        when(passwordHasher.hash("NewPassword123")).thenReturn("new-bcrypt-hash");
        when(accounts.save(account)).thenReturn(account);
        useCase.updateProfile(22L, "Student", "Campus", "CS", "S1", "Java", "AI", "NewPassword123");
        assertEquals("new-bcrypt-hash", account.getPasswordHash());
        useCase.updateProfile(22L, "Student", "Campus", "CS", "S1", "Java", "AI", "   ");
        assertEquals("new-bcrypt-hash", account.getPasswordHash());
    }

    @Test void updateProfileRejectsWeakOrOverlongNewPasswords() {
        StudentAccount account = new StudentAccount();
        when(accounts.findById(23L)).thenReturn(Optional.of(account));
        assertThrows(DomainException.class, () -> useCase.updateProfile(23L, "Student", "", "", "", "", "", "short"));
        assertThrows(DomainException.class, () -> useCase.updateProfile(23L, "Student", "", "", "", "", "", "x".repeat(73)));
        assertThrows(DomainException.class, () -> useCase.updateProfile(23L, "Student", "", "", "", "", "", "é".repeat(37)));
        verify(passwordHasher, never()).hash(anyString());
        verify(accounts, never()).save(any());
    }

    @Test void updatePhotoPathValidatesTheGeneratedUploadPathAndPersistsIt() {
        assertThrows(org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException.class,
                () -> useCase.updatePhotoPath(1L, null));
        assertThrows(org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException.class,
                () -> useCase.updatePhotoPath(1L, "/uploads/../../secret.jpg"));
        StudentAccount account = new StudentAccount();
        when(accounts.findById(12L)).thenReturn(Optional.of(account));
        when(accounts.save(account)).thenReturn(account);
        String path = "/uploads/123e4567-e89b-12d3-a456-426614174000.png";
        assertSame(account, useCase.updatePhotoPath(12L, path));
        assertEquals(path, account.getPhotoPath());
        verify(accounts).save(account);
    }

    @Test void updatePhotoPathRejectsUnknownAccount() {
        when(accounts.findById(13L)).thenReturn(Optional.empty());
        assertThrows(DomainException.class, () -> useCase.updatePhotoPath(13L,
                "/uploads/123e4567-e89b-12d3-a456-426614174000.jpg"));
    }

    @Test void listAccountsDelegatesToRepository() {
        List<StudentAccount> expected = List.of(new StudentAccount());
        when(accounts.findAll()).thenReturn(expected);
        assertSame(expected, useCase.listAccounts());
    }
}
