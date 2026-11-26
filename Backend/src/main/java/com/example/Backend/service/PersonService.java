package com.example.Backend.service;

import com.example.Backend.domain.Person;
import com.example.Backend.dto.user.GetUserDTO;
import com.example.Backend.repository.ActivationTokenRepository;
import com.example.Backend.repository.PersonRepository;
import com.example.Backend.service.interfaces.IFileStorageService;
import com.example.Backend.service.interfaces.IPersonService;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PersonService implements IPersonService {


//    @Autowired
//    private AccountRepository allAccounts;

    @Autowired
    private PersonRepository allUsers;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ActivationTokenRepository activationTokenRepository;

    @Autowired
    private IFileStorageService fileStorageService;

    @Autowired
    private  ModelMapper modelMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthService authService;

    @Override
    public GetUserDTO getUserById(Long id) {
        Person user = allUsers.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Person with id " + id + " not found"));
        GetUserDTO dto = modelMapper.map(user, GetUserDTO.class);
        dto.setEmail(user.getUserAccount().getEmail());
        return dto;
    }
}
