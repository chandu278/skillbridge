package com.skillbridge.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class LoginRequestDTO
{
    private String email;

    private String password;

}
