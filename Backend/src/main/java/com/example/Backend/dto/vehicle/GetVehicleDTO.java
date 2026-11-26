package com.example.Backend.dto.vehicle;

import com.example.Backend.domain.VehicleModel;
import com.example.Backend.domain.enums.VehicleStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class GetVehicleDTO {

    private Long id;
    private String licensePlate;
    private VehicleModel model;
    private Double maxWeight;
    private List<String> pictures;

    // --- PODACI KOJE AŽURIRA SIMULATOR ---

    private Double currentLatitude;
    private Double currentLongitude;
    private LocalDateTime lastHeartbeat;
    private VehicleStatus vehicleStatus;
    private Boolean isOnline = false;
    private String statusNote;

    public GetVehicleDTO() {
    }

}
