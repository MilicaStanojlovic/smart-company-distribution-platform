package com.example.Backend.service.interfaces;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface IAccountService {
    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;
}
