package com.skillbridge.controller;

import com.skillbridge.service.HomeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class HomeControllerTest {
    @Mock
    private HomeService homeService;
    @InjectMocks
    private HomeController homeController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(homeController).build();
    }

    @Test
    void homeReturnsServiceMessage() throws Exception {
        when(homeService.getHomeMessage()).thenReturn("Welcome to Skillbridge!");

        mockMvc.perform(get("/api/home"))
                .andExpect(status().isOk())
                .andExpect(content().string("Welcome to Skillbridge!"));

        verify(homeService).getHomeMessage();
    }
}
