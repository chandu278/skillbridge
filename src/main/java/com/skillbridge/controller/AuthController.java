package com.skillbridge.controller;

import com.skillbridge.dto.LoginRequestDTO;
import com.skillbridge.dto.LoginResponseDTO;
import com.skillbridge.dto.RegisterRequestDTO;
import com.skillbridge.dto.UserResponseDTO;
import com.skillbridge.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController
{

    private final RegistrationService registrationService;

    public AuthController(RegistrationService registrationService)
    {
        this.registrationService = registrationService;
    }


    @PostMapping("/register")
    public UserResponseDTO registerUser(@Valid @RequestBody RegisterRequestDTO registerRequestDTO)
    {
        return registrationService.registerUser(registerRequestDTO);

    }
    @PostMapping("/login")
    public LoginResponseDTO loginUser(@Valid @RequestBody LoginRequestDTO loginRequestDTO)
    {
        return  registrationService.loginUser(loginRequestDTO);
    }
}
