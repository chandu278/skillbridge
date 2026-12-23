package com.skillbridge.repository;

import com.skillbridge.model.JobSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobSkillRepository extends JpaRepository<JobSkill, Long> {
    List<JobSkill> findByJob_Id(Long jobId);

    List<JobSkill> findBySkill_Id(Long skillId);

    boolean existsByJob_IdAndSkill_Id(Long jobId, Long skillId);

    Optional<JobSkill> findByJob_IdAndSkill_Id(Long jobId, Long skillId);
}
