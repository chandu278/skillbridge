package com.skillbridge.controller;


import com.skillbridge.model.MatchResult;
import com.skillbridge.service.MatchingService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/matching")
public class MatchingController
{
    private final MatchingService matchingService;

    public MatchingController(MatchingService matchingService)
    {
        this.matchingService = matchingService;
    }


    @PostMapping("/calculate/{candidateId}/{jobId}")
    public MatchResult calculateMethod(@PathVariable Long candidateId,@PathVariable Long jobId)
    {
       return matchingService.calculateMatch(candidateId, jobId);
    }


}
