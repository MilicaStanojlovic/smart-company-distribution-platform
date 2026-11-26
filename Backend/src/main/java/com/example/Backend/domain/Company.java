package com.example.Backend.domain;

import com.example.Backend.domain.enums.RegistrationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false)
    private Long ownerId;

    @Column(nullable = false)
    private String name;

    private String address;
    private String city;
    private String country;

    @ElementCollection
    @CollectionTable(name = "company_pictures", joinColumns = @JoinColumn(name = "company_id"))
    @Column(name = "picture_path")
    private List<String> pictures;

    @ElementCollection
    @CollectionTable(name = "company_pictures", joinColumns = @JoinColumn(name = "company_id"))
    @Column(name = "picture_path")
    private List<String> documentPaths;

    @Enumerated(EnumType.STRING)
    private RegistrationStatus status = RegistrationStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToMany
    @JoinTable(
            name = "company_operating_locations",
            joinColumns = @JoinColumn(name = "company_id"),
            inverseJoinColumns = @JoinColumn(name = "location_id")
    )
    private List<Location> operatingLocations;
}