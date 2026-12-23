package com.skillbridge.service;

import com.skillbridge.model.Application;
import com.skillbridge.model.ApplicationStatus;
import com.skillbridge.model.Candidate;
import com.skillbridge.model.Job;
import com.skillbridge.repository.ApplicationRepository;
import com.skillbridge.repository.CandidateRepository;
import com.skillbridge.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {
    private final CandidateRepository candRepo;
    private final JobRepository jobRepo;
    private final ApplicationRepository appRepo;

    public ApplicationService(CandidateRepository candRepo, JobRepository jobRepo, ApplicationRepository appRepo) {
        this.candRepo = candRepo;
        this.jobRepo = jobRepo;
        this.appRepo = appRepo;
    }


    public Application applyForJob(Application application) {

        Candidate candidate = application.getCandidate();
        Job job = application.getJob();

        if (candidate == null || job == null) throw new RuntimeException("Candidate or Job cannot be null");
        if (candidate.getId() == null || job.getId() == null) {
            throw new RuntimeException("Candidate ID or Job ID cannot be null");
        }

        Candidate existingCandidate=candRepo.findById(candidate.getId()).orElseThrow(()-> new RuntimeException("Candidate not found with id: " + candidate.getId()));
        Job existingJob=jobRepo.findById(job.getId()).orElseThrow(()-> new RuntimeException("Job not found with id: " + job.getId()));

        boolean alreadyApplied=appRepo.existsByCandidate_IdAndJob_Id(existingCandidate.getId(), existingJob.getId());
        if(alreadyApplied) throw new RuntimeException("Application already applied");

        application.setCandidate(existingCandidate);
        application.setJob(existingJob);
        application.setApplicationDate(LocalDateTime.now());
        application.setStatus(ApplicationStatus.APPLIED);
        return appRepo.save(application);
    }

    public List<Application> getAllApplications()
    {

        return appRepo.findAll();
    }

    public Application getApplicationById(Long id)
    {
        return appRepo.findById(id).orElseThrow(() -> new RuntimeException("Application not found with id: " + id));
    }

    public List<Application> getApplicationsByCandidateId(Long candidateId)
    {
        return appRepo.findByCandidate_Id(candidateId);
    }
    public List<Application> getApplicationsByJobId(Long jobId)
    {
        return appRepo.findByJob_Id(jobId);
    }
    public Application updateApplicationStatus(Long applicationId, ApplicationStatus newStatus) {
        if (newStatus == null) {
            throw new RuntimeException("Application status cannot be null");
        }
         Application existingApplication = appRepo.findById(applicationId).orElseThrow(() -> new RuntimeException("Application not found with id: " + applicationId));
         existingApplication.setStatus(newStatus);
         return appRepo.save(existingApplication);
     }

     public void deleteApplication(Long applicationId) {
        Application existingApplication = appRepo.findById(applicationId).orElseThrow(() -> new RuntimeException("Application not found with id: " + applicationId));
         appRepo.delete(existingApplication);
     }
}
