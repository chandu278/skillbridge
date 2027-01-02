package com.skillbridge.controller;


import com.skillbridge.model.Job;
import com.skillbridge.service.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController

public class JobController
{
    private final  JobService jobService;

    public JobController(JobService jobService)
    {
        this.jobService = jobService;
    }

    @PostMapping("/api/jobs")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<Job> createJob(@RequestBody Job job)
    {
      return ResponseEntity.status(201).body(jobService.saveJob(job));

    }

    @GetMapping("/api/jobs/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable Long id)
    {
        Job job = jobService.getJobById(id);
        return ResponseEntity.ok(job);
    }
    @GetMapping("/api/jobs")
    public List<Job> getAllJobs()
    {

        return jobService.getJobList();
    }


    @DeleteMapping("/api/jobs/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id)
    {
        jobService.deleteJobById(id);
        return ResponseEntity.status(204).build();
    }
}
