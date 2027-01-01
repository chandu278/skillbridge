package com.skillbridge.dto;


import com.skillbridge.Enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO
{

    private String token;
    private String tokenType;
    private Long userId;
    private String email;
    private Role role;
}
