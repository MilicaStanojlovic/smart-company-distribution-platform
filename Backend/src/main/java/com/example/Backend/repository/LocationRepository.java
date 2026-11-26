package com.example.Backend.repository;

import com.example.Backend.domain.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LocationRepository extends JpaRepository<Location, Long> {
    @Query(value = "SELECT * FROM locations ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    Location findRandomLocation();

}