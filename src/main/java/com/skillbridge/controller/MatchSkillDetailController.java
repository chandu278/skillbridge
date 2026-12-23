package com.skillbridge.controller;

import com.skillbridge.model.MatchSkillDetail;
import com.skillbridge.service.MatchSkillDetailService;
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
public class MatchSkillDetailController {
    private final MatchSkillDetailService matchSkillDetailService;

    public MatchSkillDetailController(MatchSkillDetailService matchSkillDetailService) {
        this.matchSkillDetailService = matchSkillDetailService;
    }

    @PostMapping("/api/match-skill-details")
    public ResponseEntity<MatchSkillDetail> saveMatchSkillDetail(
            @RequestBody MatchSkillDetail matchSkillDetail) {
        MatchSkillDetail savedMatchSkillDetail =
                matchSkillDetailService.saveMatchSkillDetail(matchSkillDetail);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedMatchSkillDetail);
    }

    @GetMapping("/api/match-skill-details")
    public ResponseEntity<List<MatchSkillDetail>> getAllMatchSkillDetails() {
        return ResponseEntity.ok(matchSkillDetailService.getAllMatchSkillDetails());
    }

    @GetMapping("/api/match-skill-details/{id}")
    public ResponseEntity<MatchSkillDetail> getMatchSkillDetailById(@PathVariable Long id) {
        return ResponseEntity.ok(matchSkillDetailService.getMatchSkillDetailById(id));
    }

    @GetMapping("/api/match-skill-details/match-result/{matchResultId}")
    public ResponseEntity<List<MatchSkillDetail>> getMatchSkillDetailsByMatchResultId(
            @PathVariable Long matchResultId) {
        return ResponseEntity.ok(
                matchSkillDetailService.getMatchSkillDetailsByMatchResultId(matchResultId));
    }

    @GetMapping("/api/match-skill-details/skill/{skillId}")
    public ResponseEntity<List<MatchSkillDetail>> getMatchSkillDetailsBySkillId(
            @PathVariable Long skillId) {
        return ResponseEntity.ok(matchSkillDetailService.getMatchSkillDetailsBySkillId(skillId));
    }

    @PutMapping("/api/match-skill-details/{id}")
    public ResponseEntity<MatchSkillDetail> updateMatchSkillDetail(
            @PathVariable Long id,
            @RequestBody MatchSkillDetail matchSkillDetail) {
        return ResponseEntity.ok(matchSkillDetailService.updateMatchSkillDetail(id, matchSkillDetail));
    }

    @DeleteMapping("/api/match-skill-details/{id}")
    public ResponseEntity<Void> deleteMatchSkillDetail(@PathVariable Long id) {
        matchSkillDetailService.deleteMatchSkillDetail(id);
        return ResponseEntity.noContent().build();
    }
}
