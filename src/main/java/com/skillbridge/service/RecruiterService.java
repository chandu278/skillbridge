
package com.skillbridge.service;

import com.skillbridge.dto.RecruiterApplicantDTO;
import com.skillbridge.model.Application;
import com.skillbridge.model.Job;
import com.skillbridge.model.MatchResult;
import com.skillbridge.repository.ApplicationRepository;
import com.skillbridge.repository.JobRepository;
import com.skillbridge.repository.MatchResultRepo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RecruiterService {

    private final JobRepository jobRepository;
    private final MatchResultRepo matchResultRepo;
    private final ApplicationRepository applicationRepository;

    public RecruiterService(
            JobRepository jobRepository,
            MatchResultRepo matchResultRepo,
            ApplicationRepository applicationRepository) {

        this.jobRepository = jobRepository;
        this.matchResultRepo = matchResultRepo;
        this.applicationRepository = applicationRepository;
    }

    public List<RecruiterApplicantDTO> getApplicationsWithMatchScore(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found with id: " + jobId));

        List<Application> applications =
                applicationRepository.findByJob_Id(job.getId());

        List<RecruiterApplicantDTO> recruiterApplicantDTOS =
                new ArrayList<>();

        for (Application application : applications) {

            Long candidateId = application.getCandidate().getId();

            Optional<MatchResult> matchResult =
                    matchResultRepo.findByCandidate_IdAndJob_Id(
                            candidateId, jobId);

            BigDecimal score = null;

            if (matchResult.isPresent()) {
                score = matchResult.get().getMatchScore();
            }

            RecruiterApplicantDTO dto = new RecruiterApplicantDTO(
                    application.getId(),
                    candidateId,
                    application.getCandidate().getName(),
                    application.getStatus(),
                    application.getApplicationDate(),
                    score
            );

            recruiterApplicantDTOS.add(dto);
        }

        return recruiterApplicantDTOS;
    }
}
