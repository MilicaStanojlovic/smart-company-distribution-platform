package com.example.Backend.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class ActivationToken {

    @Id
    @GeneratedValue
    private Long id;

    private String token;
    private LocalDateTime expiresAt;

    @OneToOne
    private UserAccount account;
}
