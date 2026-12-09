package org.delcom.ifs25059springbootcompetia.usecase;

import org.delcom.ifs25059springbootcompetia.domain.entity.SavedRecommendationSet;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.exception.EntityNotFoundException;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;
import org.delcom.ifs25059springbootcompetia.domain.repository.SavedRecommendationSetRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SaveRecommendationsUseCaseTest {
    private StudentAccountRepository accounts;
    private SavedRecommendationSetRepository savedSets;
    private SaveRecommendationsUseCase useCase;

    @BeforeEach void setUp() {
        accounts = mock(StudentAccountRepository.class);
        savedSets = mock(SavedRecommendationSetRepository.class);
        useCase = new SaveRecommendationsUseCase(accounts, savedSets);
    }

    @Test void savePersistsRecommendationPreviewForSignedInAccount() {
        when(accounts.findById(7L)).thenReturn(Optional.of(new StudentAccount()));
        when(savedSets.save(any(SavedRecommendationSet.class))).thenAnswer(invocation -> {
            SavedRecommendationSet value = invocation.getArgument(0);
            value.setId(15L);
            return value;
        });
        String payload = "  {\"engineMode\":\"TEST\",\"recommendations\":[{\"title\":\"Demo\"}]}  ";
        SavedRecommendationSet saved = useCase.save(7L, payload);
        assertEquals(15L, saved.getId());
        assertEquals(7L, saved.getAccountId());
        assertEquals("{\"engineMode\":\"TEST\",\"recommendations\":[{\"title\":\"Demo\"}]}", saved.getRecommendationsJson());
        assertNotNull(saved.getSavedAt());
    }

    @Test void saveRejectsMissingAccount() {
        assertThrows(EntityNotFoundException.class, () -> useCase.save(null, "{}"));
        when(accounts.findById(9L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> useCase.save(9L, "{}"));
        verifyNoInteractions(savedSets);
    }

    @Test void saveRejectsEmptyInvalidAndOversizedPayloads() {
        when(accounts.findById(7L)).thenReturn(Optional.of(new StudentAccount()));
        assertThrows(ValidationException.class, () -> useCase.save(7L, null));
        assertThrows(ValidationException.class, () -> useCase.save(7L, "  "));
        assertThrows(ValidationException.class, () -> useCase.save(7L, "[]"));
        assertThrows(ValidationException.class, () -> useCase.save(7L, "{\"recommendations\":[]"));
        assertThrows(ValidationException.class, () -> useCase.save(7L, "{\"x\":1}"));
        assertThrows(ValidationException.class, () -> useCase.save(7L,
                "{\"recommendations\":\"" + "a".repeat(300_001) + "\"}"));
        verify(savedSets, never()).save(any());
    }

    @Test void listSavedReturnsOnlyTheCurrentAccountsSavedSets() {
        when(accounts.findById(7L)).thenReturn(Optional.of(new StudentAccount()));
        List<SavedRecommendationSet> expected = List.of(new SavedRecommendationSet());
        when(savedSets.findByAccountIdOrderBySavedAtDesc(7L)).thenReturn(expected);
        assertSame(expected, useCase.listSaved(7L));
    }

    @Test void listSavedRejectsAnUnknownAccount() {
        assertThrows(EntityNotFoundException.class, () -> useCase.listSaved(null));
    }
}
