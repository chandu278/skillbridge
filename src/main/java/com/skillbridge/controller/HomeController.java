package com.skillbridge.controller;


import com.skillbridge.service.HomeService;
import org.springframework.web.bind.annotation.*;

@RestController

public class HomeController {
    private final HomeService homeService;
    public HomeController(HomeService homeService) {
        this.homeService=homeService;
    }
    @GetMapping("/api/home")
    public String home() {
       return  homeService.getHomeMessage();
    }
}

