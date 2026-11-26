package com.example.Backend.repository;

import com.example.Backend.domain.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Long> {

    @Query("SELECT p FROM Person p WHERE p.userAccount.email = :email AND p.userAccount.status = 'ACTIVE'")
    Optional<Person> findByUserAccountActiveEmail(@Param("email") String email);
}
