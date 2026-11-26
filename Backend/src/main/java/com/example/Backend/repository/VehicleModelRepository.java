package com.example.Backend.repository;

import com.example.Backend.domain.VehicleModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleModelRepository extends JpaRepository<VehicleModel, Long> {
    List<VehicleModel> findAllByMakeId(Long makeId);
}
