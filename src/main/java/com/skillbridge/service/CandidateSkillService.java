
package com.skillbridge.service;

import com.skillbridge.model.Candidate;
import com.skillbridge.model.CandidateSkill;
import com.skillbridge.model.Skill;
import com.skillbridge.repository.CandidateRepository;
import com.skillbridge.repository.CandidateSkillRepository;
import com.skillbridge.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidateSkillService {

    private final CandidateSkillRepository candidateSkillRepo;
    private final CandidateRepository candidateRepo;
    private final SkillRepository skillRepo;

    public CandidateSkillService(
            CandidateSkillRepository candidateSkillRepo,
            CandidateRepository candidateRepo,
            SkillRepository skillRepo) {
        this.candidateSkillRepo = candidateSkillRepo;
        this.candidateRepo = candidateRepo;
        this.skillRepo = skillRepo;
    }


    public CandidateSkill saveCandidateSkill(CandidateSkill candidateSkill) {

        Candidate existcandidate = candidateSkill.getCandidate();
        Skill existSkill = candidateSkill.getSkill();

        if (existcandidate == null || existSkill == null) {
            throw new RuntimeException("Candidate or Skill cannot be null");
        }

        if (existcandidate.getId() == null || existSkill.getId() == null) {
            throw new RuntimeException("Candidate ID or Skill ID cannot be null");
        }

        Candidate existingCandidate = candidateRepo.findById(existcandidate.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Candidate not found with id: " + existcandidate.getId()));

        Skill existingSkill = skillRepo.findById(existSkill.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Skill not found with id: " + existSkill.getId()));

        candidateSkill.setCandidate(existingCandidate);
        candidateSkill.setSkill(existingSkill);

        if (candidateSkillRepo.existsByCandidate_IdAndSkill_Id(
                existingCandidate.getId(), existingSkill.getId())) {
            throw new RuntimeException(
                    "CandidateSkill already exists for candidateId: "
                            + existingCandidate.getId()
                            + " and skillId: " + existingSkill.getId());
        }

        return candidateSkillRepo.save(candidateSkill);
    }


    public List<CandidateSkill> getAllCandidateSkills() {
        return candidateSkillRepo.findAll();
    }

    public CandidateSkill getCandidateSkillById(Long id) {
        return candidateSkillRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "CandidateSkill not found with id: " + id));
    }


    public List<CandidateSkill> getCandidateSkillsByCandidateId(Long candidateId) {
        return candidateSkillRepo.findByCandidate_Id(candidateId);
    }


    public CandidateSkill updateCandidateSkill(Long id, CandidateSkill candidateSkill) {

        CandidateSkill existingCandidateSkill = candidateSkillRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "CandidateSkill not found with id: " + id));

        existingCandidateSkill.setProficiencyLevel(
                candidateSkill.getProficiencyLevel());

        existingCandidateSkill.setYearsOfExperience(
                candidateSkill.getYearsOfExperience());

        return candidateSkillRepo.save(existingCandidateSkill);
    }


    public void deleteCandidateSkill(Long id) {

        CandidateSkill existingCandidateSkill = candidateSkillRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "CandidateSkill not found with id: " + id));

        candidateSkillRepo.delete(existingCandidateSkill);
    }
}
