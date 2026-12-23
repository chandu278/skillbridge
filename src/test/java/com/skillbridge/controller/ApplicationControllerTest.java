package com.skillbridge.controller;

import com.skillbridge.TestFixtures;
import com.skillbridge.model.Application;
import com.skillbridge.model.ApplicationStatus;
import com.skillbridge.service.ApplicationService;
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
class ApplicationControllerTest {
    @Mock
    private ApplicationService applicationService;
    @InjectMocks
    private ApplicationController applicationController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp()
    {
        mockMvc = MockMvcBuilders.standaloneSetup(applicationController).build();
    }

    private Application sampleApplication(Long id) {
        Application application = new Application();
        application.setId(id);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setResumeUrl("resume.pdf");
        application.setCandidate(TestFixtures.candidate(3L));
        application.setJob(TestFixtures.job(4L, TestFixtures.company(5L)));
        return application;
    }

    @Test
    void applyForJobDeserializesBodyAndReturnsCreated() throws Exception {
        Application saved = sampleApplication(9L);
        when(applicationService.applyForJob(any(Application.class))).thenReturn(saved);

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeUrl\":\"resume.pdf\"," +
                                "\"candidate\":{\"name\":\"Ada\",\"email\":\"ada@example.com\"}," +
                                "\"job\":{\"jobTitle\":\"Developer\"}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.resumeUrl").value("resume.pdf"))
                .andExpect(jsonPath("$.candidate.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.job.jobTitle").value("Developer"));

        ArgumentCaptor<Application> captor = ArgumentCaptor.forClass(Application.class);
        verify(applicationService).applyForJob(captor.capture());
        assertEquals("resume.pdf", captor.getValue().getResumeUrl());
        assertEquals("Ada", captor.getValue().getCandidate().getName());
        assertEquals("Developer", captor.getValue().getJob().getJobTitle());
    }

    @Test
    void getApplicationRoutesReturnJsonAndDelegateToService() throws Exception {
        Application application = sampleApplication(2L);
        when(applicationService.getAllApplications()).thenReturn(List.of(application));
        when(applicationService.getApplicationById(2L)).thenReturn(application);
        when(applicationService.getApplicationsByCandidateId(3L)).thenReturn(List.of(application));
        when(applicationService.getApplicationsByJobId(4L)).thenReturn(List.of(application));

        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("APPLIED"));
        mockMvc.perform(get("/api/applications/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidate.email").value("ada@example.com"));
        mockMvc.perform(get("/api/applications/candidate/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].job.id").value(4));
        mockMvc.perform(get("/api/applications/job/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2));

        verify(applicationService).getAllApplications();
        verify(applicationService).getApplicationById(2L);
        verify(applicationService).getApplicationsByCandidateId(3L);
        verify(applicationService).getApplicationsByJobId(4L);
    }

    @Test
    void updateApplicationStatusReadsEnumBodyAndReturnsUpdatedApplication() throws Exception {
        Application updated = sampleApplication(7L);
        updated.setStatus(ApplicationStatus.UNDER_REVIEW);
        when(applicationService.updateApplicationStatus(7L, ApplicationStatus.UNDER_REVIEW))
                .thenReturn(updated);

        mockMvc.perform(patch("/api/applications/7/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"UNDER_REVIEW\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));

        verify(applicationService).updateApplicationStatus(7L, ApplicationStatus.UNDER_REVIEW);
    }

    @Test
    void deleteApplicationReturnsNoContentAndMalformedBodyIsRejected() throws Exception {
        mockMvc.perform(delete("/api/applications/5"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest());

        verify(applicationService).deleteApplication(5L);
        verify(applicationService, never()).applyForJob(any());
    }
}
