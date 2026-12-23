package com.skillbridge.service;

import com.skillbridge.TestFixtures;
import com.skillbridge.model.Application;
import com.skillbridge.model.ApplicationStatus;
import com.skillbridge.model.Candidate;
import com.skillbridge.model.Job;
import com.skillbridge.repository.ApplicationRepository;
import com.skillbridge.repository.CandidateRepository;
import com.skillbridge.repository.JobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private JobRepository jobRepository;
    @Mock
    private ApplicationRepository applicationRepository;
    @InjectMocks
    private ApplicationService applicationService;

    private Application application(Candidate candidate, Job job) {
        return new Application(null, null, null, "resume.pdf", candidate, job);
    }

    @Test
    void applyForJobResolvesRelationshipsSetsDefaultsAndSaves() {
        Candidate existingCandidate = TestFixtures.candidate(1L);
        Job existingJob = TestFixtures.job(2L, TestFixtures.company(3L));
        Application application = application(TestFixtures.candidate(1L),
                TestFixtures.job(2L, TestFixtures.company(3L)));
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(existingCandidate));
        when(jobRepository.findById(2L)).thenReturn(Optional.of(existingJob));
        when(applicationRepository.existsByCandidate_IdAndJob_Id(1L, 2L)).thenReturn(false);
        when(applicationRepository.save(application)).thenReturn(application);

        assertSame(application, applicationService.applyForJob(application));
        assertSame(existingCandidate, application.getCandidate());
        assertSame(existingJob, application.getJob());
        assertEquals(ApplicationStatus.APPLIED, application.getStatus());
        assertNotNull(application.getApplicationDate());
        verify(applicationRepository).save(application);
    }

    @Test
    void applyForJobRejectsDuplicateCandidateAndJobPair() {
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(TestFixtures.candidate(1L)));
        when(jobRepository.findById(2L)).thenReturn(Optional.of(TestFixtures.job(2L, null)));
        when(applicationRepository.existsByCandidate_IdAndJob_Id(1L, 2L)).thenReturn(true);

        assertEquals("Application already applied",
                assertThrows(RuntimeException.class,
                        () -> applicationService.applyForJob(application(TestFixtures.candidate(1L),
                                TestFixtures.job(2L, null)))).getMessage());
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyForJobRejectsNullRelationshipsAndIds() {
        assertEquals("Candidate or Job cannot be null",
                assertThrows(RuntimeException.class,
                        () -> applicationService.applyForJob(application(null, null))).getMessage());
        assertEquals("Candidate ID or Job ID cannot be null",
                assertThrows(RuntimeException.class,
                        () -> applicationService.applyForJob(application(TestFixtures.candidate(null),
                                TestFixtures.job(2L, null)))).getMessage());
        verifyNoInteractions(candidateRepository, jobRepository, applicationRepository);
    }

    @Test
    void applyForJobReportsMissingCandidateOrJob() {
        Application application = application(TestFixtures.candidate(1L),
                TestFixtures.job(2L, null));
        when(candidateRepository.findById(1L)).thenReturn(Optional.empty());
        assertEquals("Candidate not found with id: 1",
                assertThrows(RuntimeException.class,
                        () -> applicationService.applyForJob(application)).getMessage());

        when(candidateRepository.findById(1L)).thenReturn(Optional.of(TestFixtures.candidate(1L)));
        when(jobRepository.findById(2L)).thenReturn(Optional.empty());
        assertEquals("Job not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> applicationService.applyForJob(application)).getMessage());
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void readsReturnRepositoryResultsAndReportMissingApplication() {
        Application application = new Application();
        List<Application> applications = List.of(application);
        when(applicationRepository.findAll()).thenReturn(applications);
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.findById(2L)).thenReturn(Optional.empty());
        when(applicationRepository.findByCandidate_Id(3L)).thenReturn(applications);
        when(applicationRepository.findByJob_Id(4L)).thenReturn(applications);

        assertSame(applications, applicationService.getAllApplications());
        assertSame(application, applicationService.getApplicationById(1L));
        assertSame(applications, applicationService.getApplicationsByCandidateId(3L));
        assertSame(applications, applicationService.getApplicationsByJobId(4L));
        assertEquals("Application not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> applicationService.getApplicationById(2L)).getMessage());
        verify(applicationRepository).findAll();
        verify(applicationRepository).findByCandidate_Id(3L);
        verify(applicationRepository).findByJob_Id(4L);
    }

    @Test
    void updateApplicationStatusChangesAndPersistsStatus() {
        Application application = new Application();
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(application)).thenReturn(application);

        assertSame(application, applicationService.updateApplicationStatus(
                1L, ApplicationStatus.UNDER_REVIEW));
        assertEquals(ApplicationStatus.UNDER_REVIEW, application.getStatus());
        verify(applicationRepository).save(application);
    }

    @Test
    void updateApplicationStatusRejectsNullAndMissingApplication() {
        assertEquals("Application status cannot be null",
                assertThrows(RuntimeException.class,
                        () -> applicationService.updateApplicationStatus(1L, null)).getMessage());
        when(applicationRepository.findById(2L)).thenReturn(Optional.empty());
        assertEquals("Application not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> applicationService.updateApplicationStatus(2L, ApplicationStatus.ACCEPTED))
                        .getMessage());
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void deleteApplicationDeletesFoundApplicationAndRejectsMissing() {
        Application application = new Application();
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.findById(2L)).thenReturn(Optional.empty());

        applicationService.deleteApplication(1L);

        verify(applicationRepository).delete(application);
        assertEquals("Application not found with id: 2",
                assertThrows(RuntimeException.class,
                        () -> applicationService.deleteApplication(2L)).getMessage());
    }
}
