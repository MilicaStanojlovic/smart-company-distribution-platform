package com.example.Backend.service.interfaces;

import com.example.Backend.domain.Person;
import com.example.Backend.domain.UserAccount;
import com.example.Backend.dto.LoginDTO;
import com.example.Backend.dto.LoginResponseDTO;
import com.example.Backend.dto.RegisterCustomerDTO;
import com.example.Backend.dto.auth.RegisterManagerDTO;
import org.springframework.web.multipart.MultipartFile;

public interface IAuthService {
    void register(RegisterCustomerDTO dto, MultipartFile image);
    LoginResponseDTO login(LoginDTO dto);
    void activate(String token);

    Person getAuthenticatedUser();

    UserAccount getAuthenticatedUserAccount();

    void changePassword(String newPassword);
    void registerManager(RegisterManagerDTO dto, MultipartFile image);
}