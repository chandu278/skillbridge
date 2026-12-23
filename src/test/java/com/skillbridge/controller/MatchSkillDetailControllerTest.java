package com.skillbridge.controller;

import com.skillbridge.model.MatchSkillDetail;
import com.skillbridge.service.MatchSkillDetailService;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MatchSkillDetailControllerTest {
    @Mock
    private MatchSkillDetailService matchSkillDetailService;
    @InjectMocks
    private MatchSkillDetailController matchSkillDetailController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(matchSkillDetailController).build();
    }

    private MatchSkillDetail sampleDetail(Long id) {
        MatchSkillDetail detail = new MatchSkillDetail();
        detail.setId(id);
        detail.setRequiredLevel("Advanced");
        detail.setCandidateLevel("Intermediate");
        detail.setMatchPercentage(BigDecimal.valueOf(80));
        detail.setStatus("PARTIAL");
        return detail;
    }

    @Test
    void saveMatchSkillDetailDeserializesBodyAndReturnsCreated() throws Exception {
        MatchSkillDetail saved = sampleDetail(5L);
        when(matchSkillDetailService.saveMatchSkillDetail(any(MatchSkillDetail.class))).thenReturn(saved);

        mockMvc.perform(post("/api/match-skill-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"requiredLevel\":\"Advanced\",\"candidateLevel\":\"Intermediate\"," +
                                "\"matchPercentage\":80,\"status\":\"PARTIAL\"," +
                                "\"matchResult\":{},\"skill\":{\"skillName\":\"Java\"}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.matchPercentage").value(80))
                .andExpect(jsonPath("$.requiredLevel").value("Advanced"));

        ArgumentCaptor<MatchSkillDetail> captor = ArgumentCaptor.forClass(MatchSkillDetail.class);
        verify(matchSkillDetailService).saveMatchSkillDetail(captor.capture());
        assertEquals("Advanced", captor.getValue().getRequiredLevel());
        assertEquals("Java", captor.getValue().getSkill().getSkillName());
    }

    @Test
    void allGetRoutesReturnDetailsAndUsePathIdentifiers() throws Exception {
        MatchSkillDetail detail = sampleDetail(2L);
        when(matchSkillDetailService.getAllMatchSkillDetails()).thenReturn(List.of(detail));
        when(matchSkillDetailService.getMatchSkillDetailById(2L)).thenReturn(detail);
        when(matchSkillDetailService.getMatchSkillDetailsByMatchResultId(3L)).thenReturn(List.of(detail));
        when(matchSkillDetailService.getMatchSkillDetailsBySkillId(4L)).thenReturn(List.of(detail));

        mockMvc.perform(get("/api/match-skill-details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PARTIAL"));
        mockMvc.perform(get("/api/match-skill-details/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidateLevel").value("Intermediate"));
        mockMvc.perform(get("/api/match-skill-details/match-result/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2));
        mockMvc.perform(get("/api/match-skill-details/skill/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].matchPercentage").value(80));

        verify(matchSkillDetailService).getAllMatchSkillDetails();
        verify(matchSkillDetailService).getMatchSkillDetailById(2L);
        verify(matchSkillDetailService).getMatchSkillDetailsByMatchResultId(3L);
        verify(matchSkillDetailService).getMatchSkillDetailsBySkillId(4L);
    }

    @Test
    void updateMatchSkillDetailDeserializesBodyAndDeleteReturnsNoContent() throws Exception {
        MatchSkillDetail updated = sampleDetail(1L);
        when(matchSkillDetailService.updateMatchSkillDetail(eq(1L), any(MatchSkillDetail.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/api/match-skill-details/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"requiredLevel\":\"Advanced\",\"candidateLevel\":\"Intermediate\"," +
                                "\"matchPercentage\":80,\"status\":\"PARTIAL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PARTIAL"));
        mockMvc.perform(delete("/api/match-skill-details/1"))
                .andExpect(status().isNoContent());

        ArgumentCaptor<MatchSkillDetail> captor = ArgumentCaptor.forClass(MatchSkillDetail.class);
        verify(matchSkillDetailService).updateMatchSkillDetail(eq(1L), captor.capture());
        assertEquals(BigDecimal.valueOf(80), captor.getValue().getMatchPercentage());
        verify(matchSkillDetailService).deleteMatchSkillDetail(1L);
    }

    @Test
    void malformedMatchSkillDetailRequestReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/match-skill-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(matchSkillDetailService);
    }
}
