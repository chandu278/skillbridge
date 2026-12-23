package com.skillbridge.service;


import org.springframework.stereotype.Service;

@Service
public class HomeService {

    public String getHomeMessage()
    {
        return "Welcome to Skillbridge!";
    }
}
