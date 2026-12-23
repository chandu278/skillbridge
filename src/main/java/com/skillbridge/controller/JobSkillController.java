package com.skillbridge.controller;

import com.skillbridge.model.JobSkill;
import com.skillbridge.service.JobSkillService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class JobSkillController {
    private final JobSkillService jobSkillService;

    public JobSkillController(JobSkillService jobSkillService) {
        this.jobSkillService = jobSkillService;
    }

    @PostMapping("/job-skills")
    public ResponseEntity<JobSkill> addJobSkill(@RequestBody JobSkill jobSkill) {
        JobSkill savedJobSkill = jobSkillService.addJobSkill(jobSkill);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedJobSkill);
    }

    @GetMapping("/job-skills")
    public ResponseEntity<List<JobSkill>> getAllJobSkills() {
        return ResponseEntity.ok(jobSkillService.getAllJobSkills());
    }

    @GetMapping("/job-skills/{id}")
    public ResponseEntity<JobSkill> getJobSkillById(@PathVariable Long id) {
        return ResponseEntity.ok(jobSkillService.getJobSkillById(id));
    }

    @GetMapping("/job-skills/job/{jobId}")
    public ResponseEntity<List<JobSkill>> getJobSkillsByJobId(@PathVariable Long jobId) {
        return ResponseEntity.ok(jobSkillService.getJobSkillsByJobId(jobId));
    }

    @GetMapping("/job-skills/skill/{skillId}")
    public ResponseEntity<List<JobSkill>> getJobSkillsBySkillId(@PathVariable Long skillId) {
        return ResponseEntity.ok(jobSkillService.getJobSkillsBySkillId(skillId));
    }

    @PutMapping("/job-skills/{id}")
    public ResponseEntity<JobSkill> updateJobSkill(
            @PathVariable Long id,
            @RequestBody JobSkill jobSkill) {
        return ResponseEntity.ok(jobSkillService.updateJobSkill(id, jobSkill));
    }

    @DeleteMapping("/job-skills/{id}")
    public ResponseEntity<Void> deleteJobSkill(@PathVariable Long id) {
        jobSkillService.deleteJobSkill(id);
        return ResponseEntity.noContent().build();
    }
}
