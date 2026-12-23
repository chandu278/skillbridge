package com.skillbridge.service;

import com.skillbridge.TestFixtures;
import com.skillbridge.model.MatchResult;
import com.skillbridge.model.MatchSkillDetail;
import com.skillbridge.model.Skill;
import com.skillbridge.repository.MatchResultRepo;
import com.skillbridge.repository.MatchSkillDetailRepository;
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
class MatchSkillDetailServiceTest {
    @Mock
    private MatchSkillDetailRepository detailRepository;
    @Mock
    private MatchResultRepo matchResultRepository;
    @Mock
    private SkillRepository skillRepository;
    @InjectMocks
    private MatchSkillDetailService detailService;

    private MatchSkillDetail detail(BigDecimal percentage, MatchResult result, Skill skill) {
        return new MatchSkillDetail(null, "Advanced", "Intermediate", percentage,
                "PARTIAL", result, skill);
    }

    private void stubRelationships() {
        MatchResult matchResult = new MatchResult();
        matchResult.setId(1L);
        when(matchResultRepository.findById(1L)).thenReturn(Optional.of(matchResult));
        when(skillRepository.findById(2L)).thenReturn(Optional.of(TestFixtures.skill(2L)));
    }

    @Test
    void saveMatchSkillDetailAcceptsPercentageBoundariesAndLinksExistingEntities() {
        MatchResult result = new MatchResult();
        result.setId(1L);
        Skill skill = TestFixtures.skill(2L);
        MatchSkillDetail zero = detail(BigDecimal.ZERO, result, skill);
        MatchSkillDetail hundred = detail(BigDecimal.valueOf(100), result, skill);
        stubRelationships();
        when(detailRepository.existsByMatchResult_IdAndSkill_Id(1L, 2L)).thenReturn(false);
        when(detailRepository.save(zero)).thenReturn(zero);
        when(detailRepository.save(hundred)).thenReturn(hundred);

        assertSame(zero, detailService.saveMatchSkillDetail(zero));
        assertSame(hundred, detailService.saveMatchSkillDetail(hundred));
        assertNotNull(zero.getMatchResult());
        assertEquals(2L, zero.getSkill().getId());
        verify(detailRepository, times(2)).save(any(MatchSkillDetail.class));
    }

    @Test
    void saveMatchSkillDetailRejectsNullInputRelationshipsAndIds() {
        MatchResult resultWithoutId = new MatchResult();
        assertEquals("Match skill detail cannot be null",
                assertThrows(RuntimeException.class,
                        () -> detailService.saveMatchSkillDetail(null)).getMessage());
        assertEquals("MatchResult and Skill cannot be null",
                assertThrows(RuntimeException.class,
                        () -> detailService.saveMatchSkillDetail(detail(BigDecimal.TEN, null, null)))
                        .getMessage());
        assertEquals("MatchResult ID and Skill ID cannot be null",
                assertThrows(RuntimeException.class,
                        () -> detailService.saveMatchSkillDetail(detail(BigDecimal.TEN,
                                resultWithoutId, TestFixtures.skill(2L)))).getMessage());
        verifyNoInteractions(matchResultRepository, skillRepository, detailRepository);
    }

    @Test
    void saveMatchSkillDetailReportsMissingRelatedEntitiesAndDuplicates() {
        MatchResult result = new MatchResult();
        result.setId(1L);
        MatchSkillDetail detail = detail(BigDecimal.TEN, result, TestFixtures.skill(2L));
        when(matchResultRepository.findById(1L)).thenReturn(Optional.empty());
        assertEquals("MatchResult not found with id: 1",
                assertThrows(RuntimeException.class,
                        () -> detailService.saveMatchSkillDetail(detail)).getMessage());

        when(matchResultRepository.findById(1L)).thenReturn(Optional.of(result));
        when(skillRepository.findById(2L)).thenReturn(Optional.empty());
        assertEquals("Skill not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> detailService.saveMatchSkillDetail(detail)).getMessage());

        when(skillRepository.findById(2L)).thenReturn(Optional.of(TestFixtures.skill(2L)));
        when(detailRepository.existsByMatchResult_IdAndSkill_Id(1L, 2L)).thenReturn(true);
        assertEquals("Skill already has a detail for MatchResult id: 1",
                assertThrows(RuntimeException.class,
                        () -> detailService.saveMatchSkillDetail(detail)).getMessage());
        verify(detailRepository, never()).save(any());
    }

    @Test
    void saveMatchSkillDetailRejectsOutOfRangePercentagesAndMissingFields() {
        MatchResult result = new MatchResult();
        result.setId(1L);
        Skill skill = TestFixtures.skill(2L);
        stubRelationships();
        for (BigDecimal invalid : List.of(BigDecimal.valueOf(-0.01), BigDecimal.valueOf(100.01))) {
            assertEquals("Match percentage must be between 0 and 100",
                    assertThrows(RuntimeException.class,
                            () -> detailService.saveMatchSkillDetail(detail(invalid, result, skill)))
                            .getMessage());
        }
        assertEquals("Match percentage must be between 0 and 100",
                assertThrows(RuntimeException.class,
                        () -> detailService.saveMatchSkillDetail(detail(null, result, skill))).getMessage());

        MatchSkillDetail missingRequired = detail(BigDecimal.TEN, result, skill);
        missingRequired.setStatus(null);
        assertEquals("Required level, candidate level, and status cannot be null",
                assertThrows(RuntimeException.class,
                        () -> detailService.saveMatchSkillDetail(missingRequired)).getMessage());
        verify(detailRepository, never()).save(any());
    }

    @Test
    void readsReturnResultsAndValidateReferencedRecords() {
        MatchSkillDetail saved = new MatchSkillDetail();
        List<MatchSkillDetail> details = List.of(saved);
        when(detailRepository.findAll()).thenReturn(details);
        when(detailRepository.findById(1L)).thenReturn(Optional.of(saved));
        when(detailRepository.findById(9L)).thenReturn(Optional.empty());
        when(matchResultRepository.findById(2L)).thenReturn(Optional.of(new MatchResult()));
        when(matchResultRepository.findById(8L)).thenReturn(Optional.empty());
        when(skillRepository.findById(3L)).thenReturn(Optional.of(TestFixtures.skill(3L)));
        when(skillRepository.findById(7L)).thenReturn(Optional.empty());
        when(detailRepository.findByMatchResult_Id(2L)).thenReturn(details);
        when(detailRepository.findBySkill_Id(3L)).thenReturn(details);

        assertSame(details, detailService.getAllMatchSkillDetails());
        assertSame(saved, detailService.getMatchSkillDetailById(1L));
        assertSame(details, detailService.getMatchSkillDetailsByMatchResultId(2L));
        assertSame(details, detailService.getMatchSkillDetailsBySkillId(3L));
        assertEquals("MatchSkillDetail not found with id: 9",
                assertThrows(RuntimeException.class,
                        () -> detailService.getMatchSkillDetailById(9L)).getMessage());
        assertEquals("MatchResult not found with id: 8",
                assertThrows(RuntimeException.class,
                        () -> detailService.getMatchSkillDetailsByMatchResultId(8L)).getMessage());
        assertEquals("Skill not found with id: 7",
                assertThrows(RuntimeException.class,
                        () -> detailService.getMatchSkillDetailsBySkillId(7L)).getMessage());
        verify(detailRepository).findAll();
        verify(detailRepository).findByMatchResult_Id(2L);
        verify(detailRepository).findBySkill_Id(3L);
    }

    @Test
    void updateMatchSkillDetailChangesFieldsAndAcceptsBoundaryPercentage() {
        MatchSkillDetail existing = detail(BigDecimal.valueOf(50), null, null);
        MatchSkillDetail update = detail(BigDecimal.valueOf(100), null, null);
        when(detailRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(detailRepository.save(existing)).thenReturn(existing);

        assertSame(existing, detailService.updateMatchSkillDetail(1L, update));
        assertEquals("Advanced", existing.getRequiredLevel());
        assertEquals("Intermediate", existing.getCandidateLevel());
        assertEquals(BigDecimal.valueOf(100), existing.getMatchPercentage());
        assertEquals("PARTIAL", existing.getStatus());
        verify(detailRepository).save(existing);
    }

    @Test
    void updateMatchSkillDetailRejectsNullInvalidAndMissingInput() {
        MatchSkillDetail existing = detail(BigDecimal.TEN, null, null);
        when(detailRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(detailRepository.findById(2L)).thenReturn(Optional.empty());

        assertEquals("Match skill detail update cannot be null",
                assertThrows(RuntimeException.class,
                        () -> detailService.updateMatchSkillDetail(1L, null)).getMessage());
        assertEquals("Match percentage must be between 0 and 100",
                assertThrows(RuntimeException.class,
                        () -> detailService.updateMatchSkillDetail(1L,
                                detail(BigDecimal.valueOf(-1), null, null))).getMessage());
        MatchSkillDetail missingFields = detail(BigDecimal.TEN, null, null);
        missingFields.setRequiredLevel(null);
        assertEquals("Required level, candidate level, and status cannot be null",
                assertThrows(RuntimeException.class,
                        () -> detailService.updateMatchSkillDetail(1L, missingFields)).getMessage());
        assertEquals("MatchSkillDetail not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> detailService.updateMatchSkillDetail(2L, existing)).getMessage());
        verify(detailRepository, never()).save(any());
    }

    @Test
    void deleteMatchSkillDetailDeletesFoundRecordAndRejectsMissing() {
        MatchSkillDetail detail = new MatchSkillDetail();
        when(detailRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(detailRepository.findById(2L)).thenReturn(Optional.empty());

        detailService.deleteMatchSkillDetail(1L);

        verify(detailRepository).delete(detail);
        assertEquals("MatchSkillDetail not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> detailService.deleteMatchSkillDetail(2L)).getMessage());
    }
}
