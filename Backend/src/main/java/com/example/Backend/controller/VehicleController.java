package com.example.Backend.controller;

import com.example.Backend.domain.Vehicle;
import com.example.Backend.domain.VehicleMake;
import com.example.Backend.domain.VehicleModel;
import com.example.Backend.dto.vehicle.GetVehicleDTO;
import com.example.Backend.dto.vehicle.UpdateVehicleDTO;
import com.example.Backend.dto.vehicle.VehicleRequestDTO;
import com.example.Backend.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin(origins = "*")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping("/meta/makes")
    public ResponseEntity<List<VehicleMake>> getAllMakes() {
        return ResponseEntity.ok(vehicleService.getAllMakes());
    }

    @GetMapping("/meta/makes/{makeId}/models")
    public ResponseEntity<List<VehicleModel>> getModelsByMake(@PathVariable Long makeId) {
        return ResponseEntity.ok(vehicleService.getModelsByMake(makeId));
    }

    @GetMapping
    public ResponseEntity<Page<GetVehicleDTO>> searchVehicles(
            @RequestParam(required = false) String query,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {

        return ResponseEntity.ok(vehicleService.searchVehicles(query, pageable));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Vehicle> createVehicle(@ModelAttribute VehicleRequestDTO dto) throws IOException {
        return ResponseEntity.ok(vehicleService.createVehicle(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetVehicleDTO> getVehicleById(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getVehicleById(id));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GetVehicleDTO> updateVehicle(
            @PathVariable Long id,
            @ModelAttribute UpdateVehicleDTO dto) throws IOException {

        return ResponseEntity.ok(vehicleService.updateVehicle(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return ResponseEntity.ok().build();
    }
}