package com.skillbridge.service;

import com.skillbridge.model.Candidate;
import com.skillbridge.model.Job;
import com.skillbridge.model.MatchResult;
import com.skillbridge.repository.CandidateRepository;
import com.skillbridge.repository.JobRepository;
import com.skillbridge.repository.MatchResultRepo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MatchResultService {

    private final CandidateRepository candRepo;
    private final JobRepository jobRepo;
    private final MatchResultRepo matchResultRepo;


    public MatchResultService(CandidateRepository candRepo, JobRepository jobRepo, MatchResultRepo matchResultRepo) {
        this.candRepo = candRepo;
        this.jobRepo = jobRepo;
        this.matchResultRepo = matchResultRepo;
    }



    public MatchResult saveMatchResult(MatchResult matchResult) {

        Candidate candidate = matchResult.getCandidate();
        Job job = matchResult.getJob();

        if (candidate == null || job == null)
        {
            throw new RuntimeException("please provide both candidate and job for match result");
        }

        if(candidate.getId() == null || job.getId() == null)
        {
            throw new RuntimeException("Candidate ID or Job ID cannot be null");
        }

        Candidate existCandidate=candRepo.findById(candidate.getId()).orElseThrow(() -> new RuntimeException("Candidate not found with id: " + candidate.getId()));

        Job existJob=jobRepo.findById(job.getId()).orElseThrow(() -> new RuntimeException("Job not found with id: " + job.getId()));

        boolean isMatchResultExist= matchResultRepo.existsByCandidate_IdAndJob_Id(
                existCandidate.getId(), existJob.getId());

        if(isMatchResultExist)
        {
            throw new RuntimeException("Match result already exists for this candidate and job");
        }

        if (matchResult.getMatchScore() == null ||
                matchResult.getMatchScore().compareTo(BigDecimal.ZERO) < 0 ||
                matchResult.getMatchScore().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new RuntimeException("Match score must be between 0 and 100");
        }


        matchResult.setCalculatedAt(LocalDateTime.now());
        matchResult.setCandidate(existCandidate);
        matchResult.setJob(existJob);
        return matchResultRepo.save(matchResult);
    }

    public MatchResult getMatchResultById(Long matchResultId) {
        return matchResultRepo.findById(matchResultId)
                .orElseThrow(() -> new RuntimeException("Match result not found with id: " + matchResultId));

    }

    public List<MatchResult> getMatchResultsByCandidateId(Long candidateId)
    {
       Candidate candidate=candRepo.findById(candidateId).orElseThrow(() -> new RuntimeException("Candidate not found with id: " + candidateId));


       return matchResultRepo.findByCandidate_Id(candidate.getId());

    }

    public List<MatchResult> getMatchResultsByJobId(Long jobId)
    {
        Job job=jobRepo.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));
        return matchResultRepo.findByJob_Id(job.getId());
    }

    public MatchResult updateMatchResult(Long matchResultId,MatchResult updatedMatchResult)
    {
        MatchResult existingMatchResult=matchResultRepo.findById(matchResultId).orElseThrow(() -> new RuntimeException("Match result not found with id: " + matchResultId));

        if(updatedMatchResult.getMatchScore()!=null)
        {
            if(updatedMatchResult.getMatchScore().compareTo(BigDecimal.ZERO)<0 ||
            updatedMatchResult.getMatchScore().compareTo(BigDecimal.valueOf(100))>0)
            {
                throw new RuntimeException("Match score must be between 0 and 100");
            }
            existingMatchResult.setMatchScore(updatedMatchResult.getMatchScore());
        }
        existingMatchResult.setCalculatedAt(LocalDateTime.now());
        return matchResultRepo.save(existingMatchResult);
    }

    public void deleteMatchResult(Long matchResultId)
    {
       MatchResult existingMatchResult=matchResultRepo.findById(matchResultId).orElseThrow(() -> new RuntimeException("Match result not found with id: " + matchResultId));
       matchResultRepo.delete(existingMatchResult);
    }

    public List<MatchResult> getAllMatchResults()
    {
        return matchResultRepo.findAll();
    }

}

