package com.skillbridge.controller;

import com.skillbridge.model.MatchResult;
import com.skillbridge.service.JobRecommendationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/job-recommendations")
public class JobRecommendationController
{
    private final JobRecommendationService jobRecommendationService;


    public JobRecommendationController(JobRecommendationService jobRecommendationService) {
        this.jobRecommendationService = jobRecommendationService;
    }


    @GetMapping("/candidate/{candidateId}")
    public ResponseEntity<List<MatchResult>> getJobRecommendations(@PathVariable Long candidateId) {

        return ResponseEntity.status(HttpStatus.OK).body(jobRecommendationService.getRecommendations(candidateId));
    }

}
