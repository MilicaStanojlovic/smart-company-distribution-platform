package com.example.Backend.service.interfaces;

import com.example.Backend.domain.Vehicle;
import com.example.Backend.domain.VehicleMake;
import com.example.Backend.domain.VehicleModel;
import com.example.Backend.dto.vehicle.GetVehicleDTO;
import com.example.Backend.dto.vehicle.UpdateVehicleDTO;
import com.example.Backend.dto.vehicle.VehicleRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;

import java.io.IOException;
import java.util.List;

public interface IVehicleService {
    GetVehicleDTO getVehicleById(Long id);

    GetVehicleDTO updateVehicle(Long id, UpdateVehicleDTO dto) throws IOException;

    Vehicle createVehicle(VehicleRequestDTO dto) throws IOException;

    Page<GetVehicleDTO> searchVehicles(String query, Pageable pageable);

    void deleteVehicle(Long id);

    List<VehicleMake> getAllMakes();

    List<VehicleModel> getModelsByMake(Long makeId);

    @Scheduled(fixedRate = 10000)
    void checkVehicleStatus();
}
