package com.skillbridge.controller;

import com.skillbridge.TestFixtures;
import com.skillbridge.model.Candidate;
import com.skillbridge.service.CandidateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CandidateControllerTest {
    @Mock
    private CandidateService candidateService;
    @InjectMocks
    private CandidateController candidateController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(candidateController).build();
    }

    @Test
    void getCandidatesAndCandidateByIdReturnJson() throws Exception {
        Candidate candidate = TestFixtures.candidate(3L);
        when(candidateService.getCandidateList()).thenReturn(List.of(candidate));
        when(candidateService.findCandidateById(3)).thenReturn(candidate);

        mockMvc.perform(get("/api/candidates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].name").value("Ada Lovelace"));
        mockMvc.perform(get("/api/candidates/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ada@example.com"));

        verify(candidateService).getCandidateList();
        verify(candidateService).findCandidateById(3);
    }

    @Test
    void addCandidateDeserializesBodyAndReturnsCreated() throws Exception {
        Candidate saved = TestFixtures.candidate(5L);
        when(candidateService.addCandidate(any(Candidate.class))).thenReturn(saved);

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ada Lovelace\",\"email\":\"ada@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("Ada Lovelace"));

        ArgumentCaptor<Candidate> captor = ArgumentCaptor.forClass(Candidate.class);
        verify(candidateService).addCandidate(captor.capture());
        assertEquals("Ada Lovelace", captor.getValue().getName());
        assertEquals("ada@example.com", captor.getValue().getEmail());
    }

    @Test
    void updateCandidateDeserializesBodyAndDeleteReturnsNoContent() throws Exception {
        Candidate updated = TestFixtures.candidate(4L);
        updated.setName("Grace Hopper");
        updated.setEmail("grace@example.com");
        when(candidateService.updateCandidate(eq(4), any(Candidate.class))).thenReturn(updated);

        mockMvc.perform(put("/api/candidates/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Grace Hopper\",\"email\":\"grace@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Grace Hopper"));
        mockMvc.perform(delete("/api/candidates/4"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        ArgumentCaptor<Candidate> captor = ArgumentCaptor.forClass(Candidate.class);
        verify(candidateService).updateCandidate(eq(4), captor.capture());
        assertEquals("Grace Hopper", captor.getValue().getName());
        verify(candidateService).deleteCandidate(4);
    }

    @Test
    void searchRoutesDelegateParametersToService() throws Exception {
        when(candidateService.findCandidateByName("Ada")).thenReturn(List.of());
        when(candidateService.findCandidateByNameContaining("Ad")).thenReturn(List.of());
        when(candidateService.findCandidateByNameStartingWith("A")).thenReturn(List.of());
        when(candidateService.findCandidateByNameAndEmail("Ada", "ada@example.com")).thenReturn(List.of());
        when(candidateService.findCandidateByNameOrEmail("Ada", "ada@example.com")).thenReturn(List.of());

        mockMvc.perform(get("/api/candidates/search").param("name", "Ada"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/api/candidates/search/contains").param("name", "Ad"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/candidates/search/startsWith").param("name", "A"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/candidates/searchByNameAndEmail")
                        .param("name", "Ada").param("email", "ada@example.com"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/candidates/searchByNameOrEmail")
                        .param("name", "Ada").param("email", "ada@example.com"))
                .andExpect(status().isOk());

        verify(candidateService).findCandidateByName("Ada");
        verify(candidateService).findCandidateByNameContaining("Ad");
        verify(candidateService).findCandidateByNameStartingWith("A");
        verify(candidateService).findCandidateByNameAndEmail("Ada", "ada@example.com");
        verify(candidateService).findCandidateByNameOrEmail("Ada", "ada@example.com");
    }

    @Test
    void pagedRouteBuildsRequestedPageAndRejectsMissingRequiredSearchParameter() throws Exception {
        PageImpl<Candidate> page = new PageImpl<>(
                new ArrayList<>(List.of(TestFixtures.candidate(1L))),
                PageRequest.of(1, 5, Sort.by("name").descending()), 1);
        when(candidateService.getAllCandidates(any())).thenReturn(page);

        mockMvc.perform(get("/api/candidates/paged")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortedBy", "name")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1));
        verify(candidateService).getAllCandidates(PageRequest.of(1, 5, Sort.by("name").descending()));

        mockMvc.perform(get("/api/candidates/search"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void malformedCandidateRequestReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(candidateService);
    }
}
