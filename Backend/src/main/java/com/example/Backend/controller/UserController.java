package com.example.Backend.controller;

import com.example.Backend.domain.Person;
import com.example.Backend.domain.UserAccount;
import com.example.Backend.dto.user.UserDTO;
import com.example.Backend.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private PersonRepository personRepository;

    @GetMapping("/current")
    public ResponseEntity<UserDTO> getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Person person = personRepository.findByUserAccountActiveEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        UserAccount account = person.getUserAccount();

        UserDTO userDTO = new UserDTO(
                person.getId(),
                account.getEmail(),
                account.getRole().name(),
                account.isPasswordChanged()
        );

        return ResponseEntity.ok(userDTO);
    }
}
