package com.example.Backend.repository;

import com.example.Backend.domain.Vehicle;
import com.example.Backend.domain.enums.VehicleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    @Query("SELECT v FROM Vehicle v WHERE " +
            "LOWER(v.licensePlate) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(v.model.name) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(v.model.make.name) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<Vehicle> searchByQuery(@Param("q") String query, Pageable pageable);

    @Modifying
    @Transactional
    @Query("UPDATE Vehicle v SET v.currentLatitude = :lat, v.currentLongitude = :lon, " +
            "v.vehicleStatus = :status, v.isOnline = true, v.lastHeartbeat = CURRENT_TIMESTAMP " +
            "WHERE v.id = :id")
    void updateLocation(@Param("id") Long id, @Param("lat") Double lat,
                        @Param("lon") Double lon, @Param("status") VehicleStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE Vehicle v SET v.lastHeartbeat = CURRENT_TIMESTAMP, v.isOnline = true WHERE v.id = :id")
    void updateHeartbeat(@Param("id") Long id);

    List<Vehicle> findByIsOnlineTrue();

    @Modifying
    @Query("UPDATE Vehicle v SET v.isOnline = false " +
            "WHERE v.isOnline = true AND (v.lastHeartbeat IS NULL OR v.lastHeartbeat < :threshold)")
    int markInactiveVehicles(@Param("threshold") LocalDateTime threshold);
}