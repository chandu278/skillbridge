package com.skillbridge.service;

import com.skillbridge.Enums.ProficiencyLevel;
import com.skillbridge.TestFixtures;
import com.skillbridge.model.Candidate;
import com.skillbridge.model.CandidateSkill;
import com.skillbridge.model.Skill;
import com.skillbridge.repository.CandidateRepository;
import com.skillbridge.repository.CandidateSkillRepository;
import com.skillbridge.repository.SkillRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateSkillServiceTest {
    @Mock
    private CandidateSkillRepository candidateSkillRepository;
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private SkillRepository skillRepository;
    @InjectMocks
    private CandidateSkillService candidateSkillService;

    @Test
    void saveCandidateSkillValidatesRelationshipsAndPreventsDuplicates() {
        Candidate candidate = TestFixtures.candidate(1L);
        Skill skill = TestFixtures.skill(2L);
        CandidateSkill association = new CandidateSkill(null, candidate, skill, ProficiencyLevel.ADVANCED,
                BigDecimal.valueOf(3));
        Candidate existingCandidate = TestFixtures.candidate(1L);
        Skill existingSkill = TestFixtures.skill(2L);
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(existingCandidate));
        when(skillRepository.findById(2L)).thenReturn(Optional.of(existingSkill));
        when(candidateSkillRepository.existsByCandidate_IdAndSkill_Id(1L, 2L)).thenReturn(false);
        when(candidateSkillRepository.save(association)).thenReturn(association);

        assertSame(association, candidateSkillService.saveCandidateSkill(association));
        assertSame(existingCandidate, association.getCandidate());
        assertSame(existingSkill, association.getSkill());
        verify(candidateSkillRepository).save(association);

        when(candidateSkillRepository.existsByCandidate_IdAndSkill_Id(1L, 2L)).thenReturn(true);
        assertTrue(assertThrows(RuntimeException.class,
                () -> candidateSkillService.saveCandidateSkill(association))
                .getMessage().contains("CandidateSkill already exists"));
        verify(candidateSkillRepository, times(1)).save(association);
    }

    @Test
    void saveCandidateSkillRejectsNullRelationshipAndIds() {
        CandidateSkill noRelations = new CandidateSkill();
        CandidateSkill noCandidateId = new CandidateSkill(null, TestFixtures.candidate(null),
                TestFixtures.skill(2L), ProficiencyLevel.INTERMEDIATE, null);

        assertEquals("Candidate or Skill cannot be null",
                assertThrows(RuntimeException.class,
                        () -> candidateSkillService.saveCandidateSkill(noRelations)).getMessage());
        assertEquals("Candidate ID or Skill ID cannot be null",
                assertThrows(RuntimeException.class,
                        () -> candidateSkillService.saveCandidateSkill(noCandidateId)).getMessage());
        verifyNoInteractions(candidateRepository, skillRepository, candidateSkillRepository);
    }

    @Test
    void saveCandidateSkillRejectsMissingCandidateOrSkill() {
        CandidateSkill association = new CandidateSkill(null, TestFixtures.candidate(1L),
                TestFixtures.skill(2L), ProficiencyLevel.INTERMEDIATE, null);
        when(candidateRepository.findById(1L)).thenReturn(Optional.empty());

        assertEquals("Candidate not found with id: 1",
                assertThrows(RuntimeException.class,
                        () -> candidateSkillService.saveCandidateSkill(association)).getMessage());
        verifyNoInteractions(skillRepository);

        when(candidateRepository.findById(1L)).thenReturn(Optional.of(TestFixtures.candidate(1L)));
        when(skillRepository.findById(2L)).thenReturn(Optional.empty());
        assertEquals("Skill not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> candidateSkillService.saveCandidateSkill(association)).getMessage());
        verify(candidateSkillRepository, never()).save(any());
    }

    @Test
    void getOperationsReturnResultsAndReportMissingAssociation() {
        CandidateSkill association = new CandidateSkill();
        List<CandidateSkill> associations = List.of(association);
        when(candidateSkillRepository.findAll()).thenReturn(associations);
        when(candidateSkillRepository.findById(1L)).thenReturn(Optional.of(association));
        when(candidateSkillRepository.findById(2L)).thenReturn(Optional.empty());
        when(candidateSkillRepository.findByCandidate_Id(3L)).thenReturn(associations);

        assertSame(associations, candidateSkillService.getAllCandidateSkills());
        assertSame(association, candidateSkillService.getCandidateSkillById(1L));
        assertSame(associations, candidateSkillService.getCandidateSkillsByCandidateId(3L));
        assertEquals("CandidateSkill not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> candidateSkillService.getCandidateSkillById(2L)).getMessage());
        verify(candidateSkillRepository).findAll();
        verify(candidateSkillRepository).findByCandidate_Id(3L);
    }

    @Test
    void updateCandidateSkillChangesProficiencyAndExperience() {
        CandidateSkill existing = new CandidateSkill(null, null, null, ProficiencyLevel.BEGINNER, BigDecimal.ONE);
        CandidateSkill update = new CandidateSkill(null, null, null, ProficiencyLevel.ADVANCED, BigDecimal.TEN);
        when(candidateSkillRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(candidateSkillRepository.save(existing)).thenReturn(existing);

        assertSame(existing, candidateSkillService.updateCandidateSkill(1L, update));
        assertEquals(ProficiencyLevel.ADVANCED, existing.getProficiencyLevel());
        assertEquals(BigDecimal.TEN, existing.getYearsOfExperience());
        verify(candidateSkillRepository).save(existing);
    }

    @Test
    void updateAndDeleteReportMissingAssociation() {
        when(candidateSkillRepository.findById(8L)).thenReturn(Optional.empty());

        assertEquals("CandidateSkill not found with id: 8",
                assertThrows(RuntimeException.class,
                        () -> candidateSkillService.updateCandidateSkill(8L, new CandidateSkill()))
                        .getMessage());
        assertEquals("CandidateSkill not found with id: 8",
                assertThrows(RuntimeException.class,
                        () -> candidateSkillService.deleteCandidateSkill(8L)).getMessage());
        verify(candidateSkillRepository, never()).delete(any());
    }

    @Test
    void deleteCandidateSkillDeletesFoundAssociation() {
        CandidateSkill association = new CandidateSkill();
        when(candidateSkillRepository.findById(5L)).thenReturn(Optional.of(association));

        candidateSkillService.deleteCandidateSkill(5L);

        verify(candidateSkillRepository).delete(association);
    }
}
