package com.skillbridge.service;

import com.skillbridge.Enums.Role;
import com.skillbridge.dto.LoginRequestDTO;
import com.skillbridge.dto.LoginResponseDTO;
import com.skillbridge.dto.RegisterRequestDTO;
import com.skillbridge.dto.UserResponseDTO;
import com.skillbridge.model.User;
import com.skillbridge.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }


    public UserResponseDTO registerUser(RegisterRequestDTO registerRequestDTO) {

        boolean exists = userRepository.existsByEmail(registerRequestDTO.getEmail());
        if (exists) {
            throw new RuntimeException("User with email " + registerRequestDTO.getEmail() + " already exists");

        }
        User user = new User();
        user.setName(registerRequestDTO.getName());
        user.setEmail(registerRequestDTO.getEmail());
        user.setPassword(registerRequestDTO.getPassword());
        user.setRole(Role.CANDIDATE);

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);
        UserResponseDTO userResponseDTO = new UserResponseDTO(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole());

        return userResponseDTO;

    }

    public LoginResponseDTO loginUser(LoginRequestDTO loginRequestDTO) {
        User user = userRepository.findByEmail(loginRequestDTO.getEmail()).orElseThrow(() -> new RuntimeException("User not found with email: " + loginRequestDTO.getEmail()));

        if (!passwordEncoder.matches(loginRequestDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password for user: " + loginRequestDTO.getEmail());
        }

        String token = jwtService.generateToken(user.getEmail());

        LoginResponseDTO loginResponseDTO =new LoginResponseDTO();
        loginResponseDTO.setToken(token);
        loginResponseDTO.setTokenType("Bearer");
        loginResponseDTO.setEmail(user.getEmail());
        loginResponseDTO.setRole(user.getRole());
        loginResponseDTO.setUserId(user.getId());
        return loginResponseDTO;

    }
}
