package com.skillbridge.repository;

import com.skillbridge.model.CandidateSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateSkillRepository extends JpaRepository<CandidateSkill, Long>
{
    boolean existsByCandidate_IdAndSkill_Id(Long candidateId, Long skillId);
    List<CandidateSkill> findByCandidate_Id(Long candidateId);
}
