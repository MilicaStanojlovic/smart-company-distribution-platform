package com.example.Backend.service;

import com.example.Backend.domain.*;
import com.example.Backend.domain.enums.AccountStatus;
import com.example.Backend.domain.enums.Role;
import com.example.Backend.dto.LoginDTO;
import com.example.Backend.dto.LoginResponseDTO;
import com.example.Backend.dto.RegisterCustomerDTO;

import com.example.Backend.dto.auth.RegisterManagerDTO;
import com.example.Backend.exception.UserNotFoundException;
import com.example.Backend.repository.*;
import com.example.Backend.security.jwt.JwtTokenUtil;
import com.example.Backend.service.interfaces.IAuthService;
import com.example.Backend.service.interfaces.IFileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.example.Backend.exception.UserBlockedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService implements IAuthService {
    @Autowired
    private IFileStorageService fileStorageService;

    @Autowired
    private PersonRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    UserAccountRepository accountRepo;
    @Autowired
    CustomerRepository customerRepo;
    @Autowired
    ActivationTokenRepository tokenRepo;
    @Autowired
    PasswordEncoder encoder;
    @Autowired
    JwtTokenUtil jwtUtil;
    @Autowired EmailService emailService;

    @Autowired
    private ManagerRepository managerRepository;


    public void register(RegisterCustomerDTO dto, MultipartFile image) {
        UserAccount acc = new UserAccount();
        acc.setEmail(dto.email);
        acc.setPassword(encoder.encode(dto.password));
        acc.setStatus(AccountStatus.PENDING);
        acc.setRole(Role.CUSTOMER);
        acc.setPasswordChanged(true);

        Customer c = new Customer();
        c.setFirstName(dto.firstName);
        c.setLastName(dto.lastName);
        c.setUserAccount(acc);

        if (image != null && !image.isEmpty()) {
            String storedFileName = fileStorageService.storeFile(image);
            c.setProfileImage(storedFileName);
        } else {
            c.setProfileImage(null);
        }

        customerRepo.save(c);

        ActivationToken token = new ActivationToken();
        token.setToken(UUID.randomUUID().toString());
        token.setExpiresAt(LocalDateTime.now().plusHours(24));
        token.setAccount(acc);

        tokenRepo.save(token);
        emailService.sendActivationEmail(dto.email,dto.firstName+' '+dto.lastName, token.getToken());
    }

    public LoginResponseDTO login(LoginDTO dto) {

        UserAccount acc = accountRepo.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!encoder.matches(dto.getPassword(), acc.getPassword()))
            throw new RuntimeException("Invalid credentials");

        if (!acc.isActivated())
            throw new RuntimeException("Account not activated");

        if (acc.getStatus() == AccountStatus.BLOCKED) {
            throw new UserBlockedException("User is blocked!");
        }

        String roleName = acc.getRole().toString();

        List<String> roles = List.of("ROLE_" + roleName);

        String jwt = jwtUtil.generateToken(acc.getEmail(), roles);

        return new LoginResponseDTO(jwt, acc.isPasswordChanged());
    }

    public void activate(String token) {
        ActivationToken t = tokenRepo.findByToken(token).orElseThrow();
        t.getAccount().setActivated(true);
        t.getAccount().setStatus(AccountStatus.ACTIVE);
        accountRepo.save(t.getAccount());
    }

    @Override
    public Person getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new UsernameNotFoundException("User not authenticated.");
        }

        String userEmail = authentication.getName();

        return userRepository.findByUserAccountActiveEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user with email " + userEmail + " not found in database."));
    }

    @Override
    public UserAccount getAuthenticatedUserAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new UsernameNotFoundException("User not authenticated.");
        }

        String userEmail = authentication.getName();

        return accountRepository.findByActiveEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("Authenticated user with email " + userEmail + " not found in database."));
    }


    @Override
    public void changePassword(String newPassword) {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        UserAccount acc = accountRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        acc.setPassword(encoder.encode(newPassword));
        acc.setPasswordChanged(true);

        accountRepo.save(acc);
    }


    @CacheEvict(value = "managerSearch", allEntries = true)
    @Override
    public void registerManager(RegisterManagerDTO dto, MultipartFile image) {
        UserAccount acc = new UserAccount();
        acc.setEmail(dto.getEmail());
        acc.setPassword(encoder.encode(dto.getPassword()));
        acc.setStatus(AccountStatus.ACTIVE);
        acc.setRole(Role.MANAGER);
        acc.setPasswordChanged(false);
        acc.setActivated(true);

        Manager manager = new Manager();
        manager.setFirstName(dto.getFirstName());
        manager.setLastName(dto.getLastName());
        manager.setUserAccount(acc);

        if (image != null && !image.isEmpty()) {
            String storedFileName = fileStorageService.storeFile(image);
            manager.setProfileImage(storedFileName);
        }
        else {
            manager.setProfileImage(null);
        }

        managerRepository.save(manager);

    }
}
