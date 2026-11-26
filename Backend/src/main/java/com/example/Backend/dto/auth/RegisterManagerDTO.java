package com.example.Backend.dto.auth;


import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class RegisterManagerDTO {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private MultipartFile profileImage;
}
