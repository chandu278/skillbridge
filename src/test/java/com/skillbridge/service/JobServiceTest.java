package com.skillbridge.service;

import com.skillbridge.TestFixtures;
import com.skillbridge.model.Company;
import com.skillbridge.model.Job;
import com.skillbridge.repository.CompanyRepository;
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
class JobServiceTest {
    @Mock
    private JobRepository jobRepository;
    @Mock
    private CompanyRepository companyRepository;
    @InjectMocks
    private JobService jobService;

    @Test
    void saveJobValidatesAndUsesExistingCompany() {
        Company company = TestFixtures.company(4L);
        Company submittedCompany = TestFixtures.company(4L);
        Job job = TestFixtures.job(null, submittedCompany);
        when(companyRepository.findById(4L)).thenReturn(Optional.of(company));
        when(jobRepository.save(job)).thenReturn(job);

        assertSame(job, jobService.saveJob(job));
        assertSame(company, job.getCompany());
        verify(companyRepository).findById(4L);
        verify(jobRepository).save(job);
    }

    @Test
    void saveJobRejectsMissingCompanyAndCompanyId() {
        Job noCompany = TestFixtures.job(null, null);
        Job noCompanyId = TestFixtures.job(null, TestFixtures.company(null));

        assertEquals("Company ID is required",
                assertThrows(RuntimeException.class, () -> jobService.saveJob(noCompany)).getMessage());
        assertEquals("Company ID is required",
                assertThrows(RuntimeException.class, () -> jobService.saveJob(noCompanyId)).getMessage());
        verifyNoInteractions(companyRepository, jobRepository);
    }

    @Test
    void saveJobThrowsWhenCompanyDoesNotExist() {
        Job job = TestFixtures.job(null, TestFixtures.company(7L));
        when(companyRepository.findById(7L)).thenReturn(Optional.empty());

        assertEquals("Company not found with id: 7",
                assertThrows(RuntimeException.class, () -> jobService.saveJob(job)).getMessage());
        verify(jobRepository, never()).save(any());
    }

    @Test
    void getJobByIdAndDeleteHandleMissingJobs() {
        Job job = TestFixtures.job(1L, TestFixtures.company(2L));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(jobRepository.findById(3L)).thenReturn(Optional.empty());
        when(jobRepository.existsById(1L)).thenReturn(true);
        when(jobRepository.existsById(3L)).thenReturn(false);

        assertSame(job, jobService.getJobById(1L));
        assertEquals("Job not found",
                assertThrows(RuntimeException.class, () -> jobService.getJobById(3L)).getMessage());
        jobService.deleteJobById(1L);
        verify(jobRepository).deleteById(1L);
        assertEquals("Job not found",
                assertThrows(RuntimeException.class, () -> jobService.deleteJobById(3L)).getMessage());
        verify(jobRepository, never()).deleteById(3L);
    }

    @Test
    void getJobListReturnsRepositoryResults() {
        List<Job> jobs = List.of(TestFixtures.job(1L, TestFixtures.company(2L)));
        when(jobRepository.findAll()).thenReturn(jobs);

        assertSame(jobs, jobService.getJobList());
        verify(jobRepository).findAll();
    }
}
