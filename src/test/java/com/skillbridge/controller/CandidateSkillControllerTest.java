
package com.skillbridge.controller;

import com.skillbridge.Enums.ProficiencyLevel;
import com.skillbridge.model.CandidateSkill;
import com.skillbridge.service.CandidateSkillService;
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
class CandidateSkillControllerTest {

    @Mock
    private CandidateSkillService candidateSkillService;

    @InjectMocks
    private CandidateSkillController candidateSkillController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(candidateSkillController).build();
    }

    @Test
    void assignSkillDeserializesBodyAndReturnsCreated() throws Exception {
        CandidateSkill saved = new CandidateSkill(
                null, null, null, ProficiencyLevel.ADVANCED, BigDecimal.valueOf(3));
        saved.setId(5L);

        when(candidateSkillService.saveCandidateSkill(any(CandidateSkill.class)))
                .thenReturn(saved);

        mockMvc.perform(post("/api/candidate-skills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"proficiencyLevel\":\"ADVANCED\",\"yearsOfExperience\":3," +
                                "\"candidate\":{\"name\":\"Ada\",\"email\":\"ada@example.com\"}," +
                                "\"skill\":{\"skillName\":\"Java\"}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.proficiencyLevel").value("ADVANCED"));

        ArgumentCaptor<CandidateSkill> captor =
                ArgumentCaptor.forClass(CandidateSkill.class);

        verify(candidateSkillService).saveCandidateSkill(captor.capture());
        assertEquals(ProficiencyLevel.ADVANCED, captor.getValue().getProficiencyLevel());
        assertEquals("Ada", captor.getValue().getCandidate().getName());
        assertEquals("Java", captor.getValue().getSkill().getSkillName());
    }

    @Test
    void getRoutesReturnCandidateSkillsAndDelegateIds() throws Exception {
        CandidateSkill skill = new CandidateSkill(
                null, null, null, ProficiencyLevel.INTERMEDIATE, BigDecimal.ONE);
        skill.setId(3L);

        when(candidateSkillService.getAllCandidateSkills()).thenReturn(List.of(skill));
        when(candidateSkillService.getCandidateSkillById(3L)).thenReturn(skill);
        when(candidateSkillService.getCandidateSkillsByCandidateId(9L))
                .thenReturn(List.of(skill));

        mockMvc.perform(get("/api/candidate-skills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3));

        mockMvc.perform(get("/api/candidate-skills/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.proficiencyLevel").value("INTERMEDIATE"));

        mockMvc.perform(get("/api/candidate-skills/candidate/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].yearsOfExperience").value(1));

        verify(candidateSkillService).getAllCandidateSkills();
        verify(candidateSkillService).getCandidateSkillById(3L);
        verify(candidateSkillService).getCandidateSkillsByCandidateId(9L);
    }

    @Test
    void updateCandidateSkillAndDeleteReturnExpectedStatuses() throws Exception {
        CandidateSkill updated = new CandidateSkill(
                null, null, null, ProficiencyLevel.ADVANCED, BigDecimal.valueOf(5));

        when(candidateSkillService.updateCandidateSkill(eq(4L), any(CandidateSkill.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/api/candidate-skills/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"proficiencyLevel\":\"ADVANCED\",\"yearsOfExperience\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.proficiencyLevel").value("ADVANCED"));

        mockMvc.perform(delete("/api/candidate-skills/4"))
                .andExpect(status().isNoContent());

        ArgumentCaptor<CandidateSkill> captor =
                ArgumentCaptor.forClass(CandidateSkill.class);

        verify(candidateSkillService).updateCandidateSkill(eq(4L), captor.capture());
        assertEquals(ProficiencyLevel.ADVANCED, captor.getValue().getProficiencyLevel());
        assertEquals(BigDecimal.valueOf(5), captor.getValue().getYearsOfExperience());

        verify(candidateSkillService).deleteCandidateSkill(4L);
    }

    @Test
    void malformedCandidateSkillBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/candidate-skills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(candidateSkillService);
    }
}
