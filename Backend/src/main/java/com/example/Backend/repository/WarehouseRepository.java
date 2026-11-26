package com.example.Backend.repository;

import com.example.Backend.domain.Vehicle;
import com.example.Backend.domain.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    Page<Warehouse> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Warehouse> findByNameContainingIgnoreCaseAndLocation_CountryIgnoreCase(
            String name, String country, Pageable pageable);

    Page<Warehouse> findByNameContainingIgnoreCaseAndLocation_CityIgnoreCase(
            String name, String city, Pageable pageable);

    Page<Warehouse> findByNameContainingIgnoreCaseAndLocation_CountryIgnoreCaseAndLocation_CityIgnoreCase(
            String name, String country, String city, Pageable pageable);

    /*
    @Query("""
SELECT w FROM Warehouse w
WHERE (:search IS NULL OR LOWER(w.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
AND (:country IS NULL OR LOWER(w.location.country) = LOWER(CAST(:country AS string)))
AND (:city IS NULL OR LOWER(w.location.city) = LOWER(CAST(:city AS string)))
""")
    Page<Warehouse> searchWarehouses(
            @Param("search") String search,
            @Param("country") String country,
            @Param("city") String city,
            Pageable pageable
    );*/
    @Query("""
SELECT w FROM Warehouse w
WHERE (:search IS NULL
       OR LOWER(w.name) LIKE LOWER(CONCAT('%', :search, '%'))
       OR LOWER(w.location.country) LIKE LOWER(CONCAT('%', :search, '%'))
       OR LOWER(w.location.city) LIKE LOWER(CONCAT('%', :search, '%'))
)
""")
    Page<Warehouse> searchWarehouses(
            @Param("search") String search,
            Pageable pageable
    );
}

