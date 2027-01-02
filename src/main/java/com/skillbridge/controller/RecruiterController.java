package com.skillbridge.controller;


import com.skillbridge.dto.RecruiterApplicantDTO;
import com.skillbridge.service.RecruiterService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recruiter")
public class RecruiterController
{
    private final RecruiterService recruiterService;

    public RecruiterController(RecruiterService recruiterService) {
        this.recruiterService = recruiterService;
    }


    @GetMapping("/job/{jobId}/applicants")
    @PreAuthorize("hasRole('RECRUITER')")
    public List<RecruiterApplicantDTO> getAllApplicants(@PathVariable Long jobId)
    {
        return recruiterService.getApplicationsWithMatchScore(jobId);
    }
}
