package com.skillbridge.controller;

import com.skillbridge.model.MatchResult;
import com.skillbridge.service.MatchResultService;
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
public class MatchResultController {
    private final MatchResultService matchResultService;

    public MatchResultController(MatchResultService matchResultService) {
        this.matchResultService = matchResultService;
    }

    @PostMapping("/api/match-results")
    public ResponseEntity<MatchResult> saveMatchResult(@RequestBody MatchResult matchResult) {
        MatchResult savedMatchResult = matchResultService.saveMatchResult(matchResult);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedMatchResult);
    }

    @GetMapping("/api/match-results/{id}")
    public ResponseEntity<MatchResult> getMatchResultById(@PathVariable Long id) {
        return ResponseEntity.ok(matchResultService.getMatchResultById(id));
    }

    @GetMapping("/api/match-results/candidate/{candidateId}")
    public ResponseEntity<List<MatchResult>> getMatchResultsByCandidateId(
            @PathVariable Long candidateId) {
        return ResponseEntity.ok(matchResultService.getMatchResultsByCandidateId(candidateId));
    }

    @GetMapping("/api/match-results/job/{jobId}")
    public ResponseEntity<List<MatchResult>> getMatchResultsByJobId(@PathVariable Long jobId) {
        return ResponseEntity.ok(matchResultService.getMatchResultsByJobId(jobId));
    }

    @PutMapping("/api/match-results/{id}")
    public ResponseEntity<MatchResult> updateMatchResult(
            @PathVariable Long id,
            @RequestBody MatchResult matchResult) {
        return ResponseEntity.ok(matchResultService.updateMatchResult(id, matchResult));
    }

    @DeleteMapping("/api/match-results/{id}")
    public ResponseEntity<Void> deleteMatchResult(@PathVariable Long id) {
        matchResultService.deleteMatchResult(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/match-results")
    public ResponseEntity<List<MatchResult>> getAllMatchResults() {
        List<MatchResult> matchResults = matchResultService.getAllMatchResults();
        return ResponseEntity.ok(matchResults);
    }
}
