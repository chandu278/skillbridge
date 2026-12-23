package com.skillbridge.controller;

import com.skillbridge.TestFixtures;
import com.skillbridge.model.MatchResult;
import com.skillbridge.service.MatchResultService;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MatchResultControllerTest {
    @Mock
    private MatchResultService matchResultService;
    @InjectMocks
    private MatchResultController matchResultController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(matchResultController).build();
    }

    private MatchResult matchResult(Long id, BigDecimal score) {
        return new MatchResult(id, score, null, TestFixtures.candidate(3L),
                TestFixtures.job(4L, TestFixtures.company(5L)), new ArrayList<>());
    }

    @Test
    void saveMatchResultDeserializesBodyAndReturnsCreated() throws Exception {
        MatchResult saved = matchResult(6L, BigDecimal.valueOf(92));
        when(matchResultService.saveMatchResult(any(MatchResult.class))).thenReturn(saved);

        mockMvc.perform(post("/api/match-results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matchScore\":92,\"candidate\":{\"name\":\"Ada\"}," +
                                "\"job\":{\"jobTitle\":\"Developer\"}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.matchScore").value(92))
                .andExpect(jsonPath("$.candidate.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.job.jobTitle").value("Developer"));

        ArgumentCaptor<MatchResult> captor = ArgumentCaptor.forClass(MatchResult.class);
        verify(matchResultService).saveMatchResult(captor.capture());
        assertEquals(BigDecimal.valueOf(92), captor.getValue().getMatchScore());
        assertEquals("Ada", captor.getValue().getCandidate().getName());
        assertEquals("Developer", captor.getValue().getJob().getJobTitle());
    }

    @Test
    void allGetRoutesReturnMatchResults() throws Exception {
        MatchResult result = matchResult(2L, BigDecimal.valueOf(88));
        when(matchResultService.getAllMatchResults()).thenReturn(List.of(result));
        when(matchResultService.getMatchResultById(2L)).thenReturn(result);
        when(matchResultService.getMatchResultsByCandidateId(3L)).thenReturn(List.of(result));
        when(matchResultService.getMatchResultsByJobId(4L)).thenReturn(List.of(result));

        mockMvc.perform(get("/api/match-results"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].matchScore").value(88));
        mockMvc.perform(get("/api/match-results/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidate.id").value(3));
        mockMvc.perform(get("/api/match-results/candidate/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].job.jobTitle").value("Developer"));
        mockMvc.perform(get("/api/match-results/job/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2));

        verify(matchResultService).getAllMatchResults();
        verify(matchResultService).getMatchResultById(2L);
        verify(matchResultService).getMatchResultsByCandidateId(3L);
        verify(matchResultService).getMatchResultsByJobId(4L);
    }

    @Test
    void updateMatchResultDeserializesBodyAndDeleteReturnsNoContent() throws Exception {
        MatchResult updated = matchResult(1L, BigDecimal.valueOf(75));
        when(matchResultService.updateMatchResult(eq(1L), any(MatchResult.class))).thenReturn(updated);

        mockMvc.perform(put("/api/match-results/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matchScore\":75}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matchScore").value(75));
        mockMvc.perform(delete("/api/match-results/1"))
                .andExpect(status().isNoContent());

        ArgumentCaptor<MatchResult> captor = ArgumentCaptor.forClass(MatchResult.class);
        verify(matchResultService).updateMatchResult(eq(1L), captor.capture());
        assertEquals(BigDecimal.valueOf(75), captor.getValue().getMatchScore());
        verify(matchResultService).deleteMatchResult(1L);
    }

    @Test
    void malformedMatchResultBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/match-results")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(matchResultService);
    }
}
