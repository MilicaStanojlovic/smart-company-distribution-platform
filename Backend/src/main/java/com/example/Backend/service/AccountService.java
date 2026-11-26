package com.example.Backend.service;

import com.example.Backend.domain.UserAccount;
import com.example.Backend.repository.UserAccountRepository;
import com.example.Backend.service.interfaces.IAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class AccountService implements IAccountService, UserDetailsService {
    @Autowired
    private UserAccountRepository userAccountRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        UserAccount acc = userAccountRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found: " + email));

        return User.builder()
                .username(acc.getEmail())
                .password(acc.getPassword())
                .roles(acc.getRole().name())
                .build();
    }
}
