package com.skillbridge.dto;


import com.skillbridge.Enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserResponseDTO
{

    private Long id;
    private String name;
    private String email;
    private Role role;

}
