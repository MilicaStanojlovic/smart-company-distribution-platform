package com.example.Backend.controller;

import com.example.Backend.domain.Vehicle;
import com.example.Backend.dto.factory.FactoryProductionDTO;
import com.example.Backend.dto.product.ProductionStatsDTO;
import com.example.Backend.dto.vehicle.TelemetryDTO;
import com.example.Backend.dto.vehicle.VehicleGraphDataDTO;
import com.example.Backend.dto.warehouse.TemperatureGraphDataDTO;
import com.example.Backend.dto.warehouse.WarehouseSectorTelemetryDTO;
import com.example.Backend.service.SimulationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/simulation")
public class SimulationController {

    @Autowired private SimulationService simulationService;

    @PostMapping("/telemetry")
    public ResponseEntity<Void> receiveTelemetry(@RequestBody TelemetryDTO dto) {
        simulationService.processTelemetry(dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/active")
    public ResponseEntity<List<Vehicle>> getActiveVehicles() {
        return ResponseEntity.ok(simulationService.getOnlineVehicles());
    }

    @PostMapping("/warehouse/telemetry")
    public ResponseEntity<Void> receiveWarehouseTelemetry(@RequestBody WarehouseSectorTelemetryDTO dto) {
        simulationService.processWarehouseTelemetry(dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/history/{id}")
    public ResponseEntity<List<VehicleGraphDataDTO>> getHistory(
            @PathVariable Long id,
            @RequestParam String period, // 1W, 1M, CUSTOM...
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {

        return ResponseEntity.ok(simulationService.getVehicleDistanceHistory(id, period, from, to));
    }

    @PostMapping("/factory")
    public ResponseEntity<Void> receiveProduction(@RequestBody FactoryProductionDTO dto) {
        simulationService.processProduction(dto);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/factory/{factoryId}/production-stats")
    public ResponseEntity<ProductionStatsDTO> getProductionStats(
            @PathVariable Long factoryId,
            @RequestParam Long productId,
            @RequestParam String range,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        return ResponseEntity.ok(simulationService.getProductionHistory(factoryId, productId, range, startDate, endDate));
    }

    @GetMapping("/{id}/sectors/{sectorId}/temperature-history")
    public ResponseEntity<List<TemperatureGraphDataDTO>> getTemperatureHistory(
            @PathVariable Long id,
            @PathVariable Long sectorId,
            @RequestParam String period,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {

        // Pozivaš servis koji čita iz InfluxDB
        return ResponseEntity.ok(simulationService.getSectorTemperatureHistory(id, sectorId, period, from, to));
    }
}