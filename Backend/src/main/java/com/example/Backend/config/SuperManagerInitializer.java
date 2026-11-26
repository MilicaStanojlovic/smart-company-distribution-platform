package com.example.Backend.config;

import com.example.Backend.domain.Company;
import com.example.Backend.domain.Manager;
import com.example.Backend.domain.UserAccount;
import com.example.Backend.domain.enums.AccountStatus;
import com.example.Backend.domain.enums.Role;
import com.example.Backend.repository.CompanyRepository;
import com.example.Backend.repository.PersonRepository;
import com.example.Backend.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.SecureRandom;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;

@Component
public class SuperManagerInitializer implements CommandLineRunner {

    private static final int PASSWORD_LENGTH = 30;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PersonRepository personRepository;


    @Override
    public void run(String... args) throws Exception {
        boolean exists = userAccountRepository.existsByEmail("admin@example.com");

        if (!exists) {
            String initPassword = generateRandomPassword();

            UserAccount admin = new UserAccount();
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode(initPassword));
            admin.setRole(Role.SUPER_MANAGER);
            admin.setStatus(AccountStatus.ACTIVE);
            admin.setActivated(true);
            admin.setPasswordChanged(false);

            Manager person = new Manager();
            person.setUserAccount(admin);
            personRepository.save(person);

            savePasswordToFile(initPassword);
        }
    }


    private String generateRandomPassword() {
        SecureRandom random = new SecureRandom();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";

        StringBuilder password = new StringBuilder();

        for (int i = 0; i < PASSWORD_LENGTH; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }

        return password.toString();
    }


    private void savePasswordToFile(String password) throws IOException {
        Path path = Paths.get("admin-password.txt");
        Files.writeString(path, password);
    }
}
