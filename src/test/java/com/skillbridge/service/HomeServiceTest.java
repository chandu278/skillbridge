package com.skillbridge.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HomeServiceTest {
    private final HomeService homeService = new HomeService();

    @Test
    void getHomeMessageReturnsWelcomeMessage() {
        assertEquals("Welcome to Skillbridge!", homeService.getHomeMessage());
    }
}
