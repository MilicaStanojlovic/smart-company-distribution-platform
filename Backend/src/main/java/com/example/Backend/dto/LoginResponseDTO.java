package com.example.Backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class LoginResponseDTO {
    public String jwt;
    private boolean passwordChanged;
}
