package com.example.Backend.repository;

import com.example.Backend.domain.Company;
import com.example.Backend.domain.enums.RegistrationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    Page<Company> findAll(Pageable pageable);

    Page<Company> findByStatus(RegistrationStatus status, Pageable pageable);

    Page<Company> findAllByOwnerId(Long ownerId, Pageable pageable);
}