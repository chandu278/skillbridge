package com.skillbridge.controller;

import com.skillbridge.TestFixtures;
import com.skillbridge.model.Company;
import com.skillbridge.model.Job;
import com.skillbridge.service.JobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class JobControllerTest {
    @Mock
    private JobService jobService;
    @InjectMocks
    private JobController jobController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(jobController).build();
    }

    @Test
    void createJobDeserializesCompanyRelationshipAndReturnsCreated() throws Exception {
        Job saved = TestFixtures.job(8L, TestFixtures.company(2L));
        when(jobService.saveJob(any(Job.class))).thenReturn(saved);

        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jobTitle\":\"Developer\",\"company\":{\"companyName\":\"SkillBridge\"}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.jobTitle").value("Developer"))
                .andExpect(jsonPath("$.company.companyName").value("SkillBridge"));

        ArgumentCaptor<Job> captor = ArgumentCaptor.forClass(Job.class);
        verify(jobService).saveJob(captor.capture());
        assertEquals("Developer", captor.getValue().getJobTitle());
        assertEquals("SkillBridge", captor.getValue().getCompany().getCompanyName());
    }

    @Test
    void getJobByIdAndAllJobsReturnJson() throws Exception {
        Job job = TestFixtures.job(1L, TestFixtures.company(2L));
        when(jobService.getJobById(1L)).thenReturn(job);
        when(jobService.getJobList()).thenReturn(List.of(job));

        mockMvc.perform(get("/api/jobs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobTitle").value("Developer"));
        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].company.id").value(2));

        verify(jobService).getJobById(1L);
        verify(jobService).getJobList();
    }

    @Test
    void deleteJobReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/jobs/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(jobService).deleteJobById(1L);
    }

    @Test
    void malformedJobBodyReturnsBadRequestWithoutCallingService() throws Exception {
        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(jobService);
    }
}
