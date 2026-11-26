package com.example.Backend.domain;

import com.example.Backend.domain.enums.AccountStatus;
import com.example.Backend.domain.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "user_accounts", indexes = {
        @Index(name = "idx_account_email", columnList = "email", unique = true)
})
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(unique = true)
    private String email;

    private String password;

    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    @Enumerated(EnumType.STRING)
    private Role role; // CUSTOMER

    private boolean activated;

    private boolean passwordChanged;
}

