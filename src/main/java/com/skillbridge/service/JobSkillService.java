package com.skillbridge.service;

import com.skillbridge.model.Job;
import com.skillbridge.model.JobSkill;
import com.skillbridge.model.Skill;
import com.skillbridge.repository.JobRepository;
import com.skillbridge.repository.JobSkillRepository;
import com.skillbridge.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import com.skillbridge.Enums.ProficiencyLevel;
@Service
public class JobSkillService {
    private final JobSkillRepository jobSkillRepo;
    private final JobRepository jobRepo;
    private final SkillRepository skillRepo;

    public JobSkillService(
            JobSkillRepository jobSkillRepo,
            JobRepository jobRepo,
            SkillRepository skillRepo) {
        this.jobSkillRepo = jobSkillRepo;
        this.jobRepo = jobRepo;
        this.skillRepo = skillRepo;
    }

    public JobSkill addJobSkill(JobSkill jobSkill) {
        if (jobSkill == null) {
            throw new RuntimeException("JobSkill cannot be null");
        }

        Job job = jobSkill.getJob();
        Skill skill = jobSkill.getSkill();
        if (job == null || skill == null) {
            throw new RuntimeException("Job and Skill cannot be null");
        }
        if (job.getId() == null || skill.getId() == null) {
            throw new RuntimeException("Job ID and Skill ID cannot be null");
        }

        validateRequiredLevel(jobSkill.getRequiredLevel());
        validateWeight(jobSkill.getWeight());

        Job existingJob = jobRepo.findById(job.getId())
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + job.getId()));
        Skill existingSkill = skillRepo.findById(skill.getId())
                .orElseThrow(() -> new RuntimeException("Skill not found with id: " + skill.getId()));

        if (jobSkillRepo.existsByJob_IdAndSkill_Id(existingJob.getId(), existingSkill.getId())) {
            throw new RuntimeException("JobSkill already exists for jobId: "
                    + existingJob.getId() + " and skillId: " + existingSkill.getId());
        }

        jobSkill.setJob(existingJob);
        jobSkill.setSkill(existingSkill);
        return jobSkillRepo.save(jobSkill);
    }

    public List<JobSkill> getAllJobSkills() {
        return jobSkillRepo.findAll();
    }

    public JobSkill getJobSkillById(Long id) {
        return jobSkillRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("JobSkill not found with id: " + id));
    }

    public List<JobSkill> getJobSkillsByJobId(Long jobId) {
        return jobSkillRepo.findByJob_Id(jobId);
    }

    public List<JobSkill> getJobSkillsBySkillId(Long skillId) {
        return jobSkillRepo.findBySkill_Id(skillId);
    }

    public JobSkill updateJobSkill(Long id, JobSkill updatedJobSkill) {
        if (updatedJobSkill == null) {
            throw new RuntimeException("JobSkill update cannot be null");
        }

        JobSkill existingJobSkill = jobSkillRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("JobSkill not found with id: " + id));

        validateRequiredLevel(updatedJobSkill.getRequiredLevel());
        validateWeight(updatedJobSkill.getWeight());

        existingJobSkill.setRequiredLevel(updatedJobSkill.getRequiredLevel());
        existingJobSkill.setWeight(updatedJobSkill.getWeight());
        return jobSkillRepo.save(existingJobSkill);
    }

    public void deleteJobSkill(Long id) {
        JobSkill existingJobSkill = jobSkillRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("JobSkill not found with id: " + id));
        jobSkillRepo.delete(existingJobSkill);
    }

    private void validateRequiredLevel(ProficiencyLevel requiredLevel) {
        if (requiredLevel == null) {
            throw new RuntimeException("Required level cannot be null");
        }
    }

    private void validateWeight(BigDecimal weight) {
        if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0
                || weight.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new RuntimeException("Weight must be greater than 0 and no more than 100");
        }
    }
}
