package com.skillbridge.service;

import com.skillbridge.TestFixtures;
import com.skillbridge.model.Candidate;
import com.skillbridge.model.Job;
import com.skillbridge.model.MatchResult;
import com.skillbridge.repository.CandidateRepository;
import com.skillbridge.repository.JobRepository;
import com.skillbridge.repository.MatchResultRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchResultServiceTest {
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private JobRepository jobRepository;
    @Mock
    private MatchResultRepo matchResultRepository;
    @InjectMocks
    private MatchResultService matchResultService;

    private MatchResult result(BigDecimal score, Candidate candidate, Job job) {
        return new MatchResult(null, score, null, candidate, job, new ArrayList<>());
    }

    private void stubValidRelationships() {
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(TestFixtures.candidate(1L)));
        when(jobRepository.findById(2L)).thenReturn(Optional.of(TestFixtures.job(2L, null)));
    }

    @Test
    void saveMatchResultAcceptsScoreBoundariesAndSetsRelationships() {
        MatchResult zero = result(BigDecimal.ZERO, TestFixtures.candidate(1L), TestFixtures.job(2L, null));
        MatchResult hundred = result(BigDecimal.valueOf(100),
                TestFixtures.candidate(1L), TestFixtures.job(2L, null));
        stubValidRelationships();
        when(matchResultRepository.existsByCandidate_IdAndJob_Id(1L, 2L)).thenReturn(false);
        when(matchResultRepository.save(zero)).thenReturn(zero);
        when(matchResultRepository.save(hundred)).thenReturn(hundred);

        assertSame(zero, matchResultService.saveMatchResult(zero));
        assertSame(hundred, matchResultService.saveMatchResult(hundred));
        assertEquals(1L, zero.getCandidate().getId());
        assertEquals(2L, zero.getJob().getId());
        assertNotNull(zero.getCalculatedAt());
        verify(matchResultRepository, times(2)).save(any(MatchResult.class));
    }

    @Test
    void saveMatchResultRejectsNullRelationshipAndIds() {
        assertEquals("please provide both candidate and job for match result",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.saveMatchResult(result(BigDecimal.TEN, null, null)))
                        .getMessage());
        assertEquals("Candidate ID or Job ID cannot be null",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.saveMatchResult(result(BigDecimal.TEN,
                                TestFixtures.candidate(null), TestFixtures.job(2L, null))))
                        .getMessage());
        verifyNoInteractions(candidateRepository, jobRepository, matchResultRepository);
    }

    @Test
    void saveMatchResultRejectsMissingCandidateOrJob() {
        MatchResult matchResult = result(BigDecimal.TEN,
                TestFixtures.candidate(1L), TestFixtures.job(2L, null));
        when(candidateRepository.findById(1L)).thenReturn(Optional.empty());
        assertEquals("Candidate not found with id: 1",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.saveMatchResult(matchResult)).getMessage());

        when(candidateRepository.findById(1L)).thenReturn(Optional.of(TestFixtures.candidate(1L)));
        when(jobRepository.findById(2L)).thenReturn(Optional.empty());
        assertEquals("Job not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.saveMatchResult(matchResult)).getMessage());
    }

    @Test
    void saveMatchResultRejectsDuplicatePairAndInvalidScores() {
        stubValidRelationships();
        when(matchResultRepository.existsByCandidate_IdAndJob_Id(1L, 2L)).thenReturn(true);
        MatchResult duplicate = result(BigDecimal.TEN,
                TestFixtures.candidate(1L), TestFixtures.job(2L, null));
        assertEquals("Match result already exists for this candidate and job",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.saveMatchResult(duplicate)).getMessage());

        when(matchResultRepository.existsByCandidate_IdAndJob_Id(1L, 2L)).thenReturn(false);
        for (BigDecimal invalid : List.of(BigDecimal.valueOf(-0.01), BigDecimal.valueOf(100.01))) {
            MatchResult invalidResult = result(invalid,
                    TestFixtures.candidate(1L), TestFixtures.job(2L, null));
            assertEquals("Match score must be between 0 and 100",
                    assertThrows(RuntimeException.class,
                            () -> matchResultService.saveMatchResult(invalidResult)).getMessage());
        }
        MatchResult nullScore = result(null, TestFixtures.candidate(1L), TestFixtures.job(2L, null));
        assertEquals("Match score must be between 0 and 100",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.saveMatchResult(nullScore)).getMessage());
        verify(matchResultRepository, never()).save(any());
    }

    @Test
    void readOperationsReturnResultsAndValidateRelatedRecords() {
        MatchResult matchResult = result(BigDecimal.TEN, null, null);
        List<MatchResult> results = List.of(matchResult);
        when(matchResultRepository.findAll()).thenReturn(results);
        when(matchResultRepository.findById(1L)).thenReturn(Optional.of(matchResult));
        when(matchResultRepository.findById(9L)).thenReturn(Optional.empty());
        when(candidateRepository.findById(2L)).thenReturn(Optional.of(TestFixtures.candidate(2L)));
        when(candidateRepository.findById(8L)).thenReturn(Optional.empty());
        when(jobRepository.findById(3L)).thenReturn(Optional.of(TestFixtures.job(3L, null)));
        when(jobRepository.findById(7L)).thenReturn(Optional.empty());
        when(matchResultRepository.findByCandidate_Id(2L)).thenReturn(results);
        when(matchResultRepository.findByJob_Id(3L)).thenReturn(results);

        assertSame(results, matchResultService.getAllMatchResults());
        assertSame(matchResult, matchResultService.getMatchResultById(1L));
        assertSame(results, matchResultService.getMatchResultsByCandidateId(2L));
        assertSame(results, matchResultService.getMatchResultsByJobId(3L));
        assertEquals("Match result not found with id: 9",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.getMatchResultById(9L)).getMessage());
        assertEquals("Candidate not found with id: 8",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.getMatchResultsByCandidateId(8L)).getMessage());
        assertEquals("Job not found with id: 7",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.getMatchResultsByJobId(7L)).getMessage());
        verify(matchResultRepository).findAll();
        verify(matchResultRepository).findByCandidate_Id(2L);
        verify(matchResultRepository).findByJob_Id(3L);
    }

    @Test
    void updateMatchResultAcceptsBoundariesAndRefreshesTimestamp() {
        MatchResult existing = result(BigDecimal.valueOf(50), null, null);
        MatchResult update = result(BigDecimal.ZERO, null, null);
        when(matchResultRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(matchResultRepository.save(existing)).thenReturn(existing);

        assertSame(existing, matchResultService.updateMatchResult(1L, update));
        assertEquals(BigDecimal.ZERO, existing.getMatchScore());
        assertNotNull(existing.getCalculatedAt());

        update.setMatchScore(BigDecimal.valueOf(100));
        assertSame(existing, matchResultService.updateMatchResult(1L, update));
        assertEquals(BigDecimal.valueOf(100), existing.getMatchScore());
        verify(matchResultRepository, times(2)).save(existing);
    }

    @Test
    void updateMatchResultRejectsInvalidScoreAndMissingResult() {
        MatchResult existing = result(BigDecimal.TEN, null, null);
        when(matchResultRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(matchResultRepository.findById(2L)).thenReturn(Optional.empty());
        MatchResult invalid = result(BigDecimal.valueOf(101), null, null);

        assertEquals("Match score must be between 0 and 100",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.updateMatchResult(1L, invalid)).getMessage());
        assertEquals("Match result not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.updateMatchResult(2L, invalid)).getMessage());
        verify(matchResultRepository, never()).save(any());
    }

    @Test
    void deleteMatchResultDeletesFoundResultAndReportsMissing() {
        MatchResult existing = result(BigDecimal.TEN, null, null);
        when(matchResultRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(matchResultRepository.findById(2L)).thenReturn(Optional.empty());

        matchResultService.deleteMatchResult(1L);

        verify(matchResultRepository).delete(existing);
        assertEquals("Match result not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> matchResultService.deleteMatchResult(2L)).getMessage());
    }
}
