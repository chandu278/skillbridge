package com.skillbridge.controller;

import com.skillbridge.model.Candidate;
import com.skillbridge.service.CandidateService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CandidateController {
    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping("api/candidates")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Candidate> addCandidate(@RequestBody Candidate candidate) {
        Candidate savedCandidate = candidateService.addCandidate(candidate);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCandidate);

    }

    @GetMapping("api/candidates")
    public List<Candidate> getCandidates() {
        return candidateService.getCandidateList();
    }

    @GetMapping("api/candidates/{id}")
    public Candidate getCandidateById(@PathVariable int id) {
        return candidateService.findCandidateById(id);
    }

    @PreAuthorize("hasAnyRole('CANDIDATE','ADMIN')")
    @PutMapping("api/candidates/{id}")
    public ResponseEntity<Candidate> updateCandidate(@PathVariable int id, @RequestBody Candidate candidate) {

        return ResponseEntity.status(HttpStatus.OK).body(candidateService.updateCandidate(id, candidate));
    }

    @PreAuthorize("hasAnyRole('CANDIDATE','ADMIN')")
    @DeleteMapping("api/candidates/{id}")
    public ResponseEntity<Void> deleteCandidate(@PathVariable int id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("api/candidates/search")
    public List<Candidate> searchCandidateByName(@RequestParam String name) {
        return candidateService.findCandidateByName(name);
    }

    @GetMapping("api/candidates/search/contains")
    public List<Candidate> searchCandidateByNameContaining(@RequestParam String name) {
        return candidateService.findCandidateByNameContaining(name);
    }

    @GetMapping("api/candidates/search/startsWith")
    public List<Candidate> searchCandidateByNameStartingWith(@RequestParam String name) {
        return candidateService.findCandidateByNameStartingWith(name);
    }

    @GetMapping("api/candidates/searchByNameAndEmail")
    public List<Candidate>searchCandidateByNameAndEmail(@RequestParam String name,@RequestParam String email){
        return candidateService.findCandidateByNameAndEmail(name, email);
    }
    @GetMapping("api/candidates/searchByNameOrEmail")
    public List<Candidate>searchCandidateByNameOrEmail(@RequestParam String name,@RequestParam String email){
        return candidateService.findCandidateByNameOrEmail(name, email);
    }

    @GetMapping("api/candidates/paged")
    public Page<Candidate> getAllCandidates(
                                            @RequestParam(value = "page", defaultValue = "0") int page,
                                            @RequestParam(value = "size", defaultValue = "10") int size,
                                            @RequestParam(value="sortedBy",defaultValue="id") String sortedBy,
                                            @RequestParam(value="direction",defaultValue = "asc")String direction)

    {
        Pageable pageable;
        if(direction.equals("asc"))
            pageable = PageRequest.of(page, size, Sort.by(sortedBy).ascending());
        else
            pageable = PageRequest.of(page, size, Sort.by(sortedBy).descending());
        return candidateService.getAllCandidates(pageable);
    }

}
