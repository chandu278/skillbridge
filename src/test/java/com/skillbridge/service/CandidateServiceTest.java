package com.skillbridge.service;

import com.skillbridge.TestFixtures;
import com.skillbridge.model.Candidate;
import com.skillbridge.model.CandidateProfile;
import com.skillbridge.repository.CandidateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {
    @Mock
    private CandidateRepository candidateRepository;
    @InjectMocks
    private CandidateService candidateService;

    @Test
    void addCandidateLinksProfileAndSavesCandidate() {
        Candidate candidate = TestFixtures.candidate(null);
        CandidateProfile profile = new CandidateProfile();
        profile.setResumeUrl("resume.pdf");
        candidate.setCandProfile(profile);
        when(candidateRepository.save(candidate)).thenReturn(candidate);

        Candidate actual = candidateService.addCandidate(candidate);

        assertSame(candidate, actual);
        assertSame(candidate, profile.getCandidate());
        verify(candidateRepository).save(candidate);
    }

    @Test
    void getCandidateListReturnsRepositoryResults() {
        List<Candidate> candidates = List.of(TestFixtures.candidate(1L));
        when(candidateRepository.findAll()).thenReturn(candidates);

        assertSame(candidates, candidateService.getCandidateList());
        verify(candidateRepository).findAll();
    }

    @Test
    void findCandidateByIdReturnsCandidateAndThrowsWhenMissing() {
        Candidate candidate = TestFixtures.candidate(4L);
        when(candidateRepository.findById(4L)).thenReturn(Optional.of(candidate));
        when(candidateRepository.findById(5L)).thenReturn(Optional.empty());

        assertSame(candidate, candidateService.findCandidateById(4));
        RuntimeException error = assertThrows(RuntimeException.class,
                () -> candidateService.findCandidateById(5));
        assertEquals("Candidate not found with id: 5", error.getMessage());
    }

    @Test
    void updateCandidateCopiesEditableFieldsAndThrowsWhenMissing() {
        Candidate existing = TestFixtures.candidate(3L);
        Candidate update = TestFixtures.candidate(null);
        update.setName("Grace Hopper");
        update.setEmail("grace@example.com");
        when(candidateRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(candidateRepository.save(existing)).thenReturn(existing);
        when(candidateRepository.findById(9L)).thenReturn(Optional.empty());

        Candidate actual = candidateService.updateCandidate(3, update);

        assertSame(existing, actual);
        assertEquals("Grace Hopper", existing.getName());
        assertEquals("grace@example.com", existing.getEmail());
        RuntimeException error = assertThrows(RuntimeException.class,
                () -> candidateService.updateCandidate(9, update));
        assertEquals("Candidate not found with id: 9", error.getMessage());
    }

    @Test
    void deleteCandidateDeletesFoundCandidateAndRejectsMissingCandidate() {
        Candidate candidate = TestFixtures.candidate(2L);
        when(candidateRepository.findById(2L)).thenReturn(Optional.of(candidate));
        when(candidateRepository.findById(8L)).thenReturn(Optional.empty());

        candidateService.deleteCandidate(2);

        verify(candidateRepository).delete(candidate);
        assertEquals("Candidate not found with id: 8",
                assertThrows(RuntimeException.class, () -> candidateService.deleteCandidate(8))
                        .getMessage());
        verify(candidateRepository, never()).delete(null);
    }

    @Test
    void searchesAndPagedResultsDelegateToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Candidate> page = new PageImpl<>(List.of(TestFixtures.candidate(1L)));
        when(candidateRepository.findByName("Ada")).thenReturn(List.of());
        when(candidateRepository.findByNameContaining("Ad")).thenReturn(List.of());
        when(candidateRepository.findByNameStartingWith("A")).thenReturn(List.of());
        when(candidateRepository.findByNameAndEmail("Ada", "ada@example.com")).thenReturn(List.of());
        when(candidateRepository.findByNameOrEmail("Ada", "ada@example.com")).thenReturn(List.of());
        when(candidateRepository.findAll(pageable)).thenReturn(page);

        assertTrue(candidateService.findCandidateByName("Ada").isEmpty());
        assertTrue(candidateService.findCandidateByNameContaining("Ad").isEmpty());
        assertTrue(candidateService.findCandidateByNameStartingWith("A").isEmpty());
        assertTrue(candidateService.findCandidateByNameAndEmail("Ada", "ada@example.com").isEmpty());
        assertTrue(candidateService.findCandidateByNameOrEmail("Ada", "ada@example.com").isEmpty());
        assertSame(page, candidateService.getAllCandidates(pageable));

        verify(candidateRepository).findByName("Ada");
        verify(candidateRepository).findByNameContaining("Ad");
        verify(candidateRepository).findByNameStartingWith("A");
        verify(candidateRepository).findByNameAndEmail("Ada", "ada@example.com");
        verify(candidateRepository).findByNameOrEmail("Ada", "ada@example.com");
        verify(candidateRepository).findAll(pageable);
    }
}
