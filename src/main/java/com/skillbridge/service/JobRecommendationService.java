package com.skillbridge.service;


import com.skillbridge.model.Candidate;
import com.skillbridge.model.Job;
import com.skillbridge.model.JobSkill;
import com.skillbridge.model.MatchResult;
import com.skillbridge.repository.CandidateRepository;
import com.skillbridge.repository.JobRepository;
import com.skillbridge.repository.JobSkillRepository;
import com.skillbridge.repository.MatchResultRepo;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class JobRecommendationService {

    private final JobRepository jobRepo;
    private final CandidateRepository candidateRepo;
    private final MatchResultRepo matchResultRepo;
    private final MatchingService matchingService;
    private final JobSkillRepository jobSkillRepo;
    public JobRecommendationService(JobRepository jobRepo, CandidateRepository candidateRepo, MatchResultRepo matchResultRepo, MatchingService matchingService, JobSkillRepository jobSkillRepo) {
        this.jobRepo = jobRepo;
        this.candidateRepo = candidateRepo;
        this.matchResultRepo = matchResultRepo;
        this.matchingService = matchingService;
        this.jobSkillRepo = jobSkillRepo;
    }


    public List<MatchResult> getRecommendations(Long candidateId) {

        candidateRepo.findById(candidateId).orElseThrow(() -> new RuntimeException("Candidate not found with id: " + candidateId));
        List<MatchResult> matchResultList = new ArrayList<>();
        List<Job> allJobs = jobRepo.findAll();
        for (Job job : allJobs) {


            List<JobSkill> requiredSkill = jobSkillRepo.findByJob_Id(job.getId());

            if(requiredSkill.isEmpty()){
                continue;
            }
            Optional<MatchResult>existingMatch=matchResultRepo.findByCandidate_IdAndJob_Id(candidateId, job.getId());
            if(existingMatch.isPresent()) {
                matchResultList.add(existingMatch.get());
            }
            else {
                MatchResult matchResult = matchingService.calculateMatch(candidateId, job.getId());
                matchResultList.add(matchResult);
            }


        }
        return matchResultList;
    }
}

