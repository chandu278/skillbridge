package com.skillbridge.controller;

import com.skillbridge.model.CandidateSkill;
import com.skillbridge.service.CandidateSkillService;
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
public class CandidateSkillController {
    private final CandidateSkillService candidateSkillService;

    public CandidateSkillController(CandidateSkillService candidateSkillService) {
        this.candidateSkillService = candidateSkillService;
    }

    @PostMapping("/api/candidate-skills")
    public ResponseEntity<CandidateSkill> assignSkill(@RequestBody CandidateSkill candidateSkill) {
        CandidateSkill savedCandidateSkill = candidateSkillService.saveCandidateSkill(candidateSkill);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCandidateSkill);
    }

    @GetMapping("/api/candidate-skills")
    public ResponseEntity<List<CandidateSkill>> getAllCandidateSkills() {
        return ResponseEntity.ok(candidateSkillService.getAllCandidateSkills());
    }

    @GetMapping("/api/candidate-skills/{id}")
    public ResponseEntity<CandidateSkill> getCandidateSkillById(@PathVariable Long id) {
        return ResponseEntity.ok(candidateSkillService.getCandidateSkillById(id));
    }

    @GetMapping("/api/candidate-skills/candidate/{candidateId}")
    public ResponseEntity<List<CandidateSkill>> getCandidateSkillsByCandidateId(
            @PathVariable Long candidateId) {
        return ResponseEntity.ok(candidateSkillService.getCandidateSkillsByCandidateId(candidateId));
    }

    @PutMapping("/api/candidate-skills/{id}")
    public ResponseEntity<CandidateSkill> updateCandidateSkill(
            @PathVariable Long id,
            @RequestBody CandidateSkill candidateSkill) {
        return ResponseEntity.ok(candidateSkillService.updateCandidateSkill(id, candidateSkill));
    }

    @DeleteMapping("/api/candidate-skills/{id}")
    public ResponseEntity<Void> deleteCandidateSkill(@PathVariable Long id) {
        candidateSkillService.deleteCandidateSkill(id);
        return ResponseEntity.noContent().build();
    }
}
