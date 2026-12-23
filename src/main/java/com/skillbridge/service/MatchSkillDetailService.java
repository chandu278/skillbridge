package com.skillbridge.service;

import com.skillbridge.model.MatchResult;
import com.skillbridge.model.MatchSkillDetail;
import com.skillbridge.model.Skill;
import com.skillbridge.repository.MatchResultRepo;
import com.skillbridge.repository.MatchSkillDetailRepository;
import com.skillbridge.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MatchSkillDetailService {
    private final MatchSkillDetailRepository matchSkillDetailRepo;
    private final MatchResultRepo matchResultRepo;
    private final SkillRepository skillRepo;

    public MatchSkillDetailService(
            MatchSkillDetailRepository matchSkillDetailRepo,
            MatchResultRepo matchResultRepo,
            SkillRepository skillRepo) {
        this.matchSkillDetailRepo = matchSkillDetailRepo;
        this.matchResultRepo = matchResultRepo;
        this.skillRepo = skillRepo;
    }

    public MatchSkillDetail saveMatchSkillDetail(MatchSkillDetail matchSkillDetail) {
        if (matchSkillDetail == null) {
            throw new RuntimeException("Match skill detail cannot be null");
        }

        MatchResult matchResult = matchSkillDetail.getMatchResult();
        Skill skill = matchSkillDetail.getSkill();
        if (matchResult == null || skill == null) {
            throw new RuntimeException("MatchResult and Skill cannot be null");
        }
        if (matchResult.getId() == null || skill.getId() == null) {
            throw new RuntimeException("MatchResult ID and Skill ID cannot be null");
        }

        MatchResult existingMatchResult = matchResultRepo.findById(matchResult.getId())
                .orElseThrow(() -> new RuntimeException(
                        "MatchResult not found with id: " + matchResult.getId()));
        Skill existingSkill = skillRepo.findById(skill.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Skill not found with id: " + skill.getId()));

        validateMatchPercentage(matchSkillDetail.getMatchPercentage());
        validateRequiredFields(matchSkillDetail);

        if (matchSkillDetailRepo.existsByMatchResult_IdAndSkill_Id(
                existingMatchResult.getId(), existingSkill.getId())) {
            throw new RuntimeException(
                    "Skill already has a detail for MatchResult id: " + existingMatchResult.getId());
        }

        matchSkillDetail.setMatchResult(existingMatchResult);
        matchSkillDetail.setSkill(existingSkill);
        return matchSkillDetailRepo.save(matchSkillDetail);
    }

    public List<MatchSkillDetail> getAllMatchSkillDetails() {
        return matchSkillDetailRepo.findAll();
    }

    public MatchSkillDetail getMatchSkillDetailById(Long id) {
        return matchSkillDetailRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("MatchSkillDetail not found with id: " + id));
    }

    public List<MatchSkillDetail> getMatchSkillDetailsByMatchResultId(Long matchResultId) {
        matchResultRepo.findById(matchResultId)
                .orElseThrow(() -> new RuntimeException("MatchResult not found with id: " + matchResultId));
        return matchSkillDetailRepo.findByMatchResult_Id(matchResultId);
    }

    public List<MatchSkillDetail> getMatchSkillDetailsBySkillId(Long skillId) {
        skillRepo.findById(skillId)
                .orElseThrow(() -> new RuntimeException("Skill not found with id: " + skillId));
        return matchSkillDetailRepo.findBySkill_Id(skillId);
    }

    public MatchSkillDetail updateMatchSkillDetail(Long id, MatchSkillDetail updatedMatchSkillDetail) {
        if (updatedMatchSkillDetail == null) {
            throw new RuntimeException("Match skill detail update cannot be null");
        }

        MatchSkillDetail existingMatchSkillDetail = matchSkillDetailRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("MatchSkillDetail not found with id: " + id));

        validateMatchPercentage(updatedMatchSkillDetail.getMatchPercentage());
        validateRequiredFields(updatedMatchSkillDetail);

        existingMatchSkillDetail.setRequiredLevel(updatedMatchSkillDetail.getRequiredLevel());
        existingMatchSkillDetail.setCandidateLevel(updatedMatchSkillDetail.getCandidateLevel());
        existingMatchSkillDetail.setMatchPercentage(updatedMatchSkillDetail.getMatchPercentage());
        existingMatchSkillDetail.setStatus(updatedMatchSkillDetail.getStatus());

        return matchSkillDetailRepo.save(existingMatchSkillDetail);
    }

    public void deleteMatchSkillDetail(Long id) {
        MatchSkillDetail existingMatchSkillDetail = matchSkillDetailRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("MatchSkillDetail not found with id: " + id));
        matchSkillDetailRepo.delete(existingMatchSkillDetail);
    }

    private void validateMatchPercentage(BigDecimal matchPercentage) {
        if (matchPercentage == null
                || matchPercentage.compareTo(BigDecimal.ZERO) < 0
                || matchPercentage.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new RuntimeException("Match percentage must be between 0 and 100");
        }
    }

    private void validateRequiredFields(MatchSkillDetail matchSkillDetail) {
        if (matchSkillDetail.getRequiredLevel() == null
                || matchSkillDetail.getCandidateLevel() == null
                || matchSkillDetail.getStatus() == null) {
            throw new RuntimeException("Required level, candidate level, and status cannot be null");
        }
    }
}
