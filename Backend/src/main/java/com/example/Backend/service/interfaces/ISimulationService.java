package com.example.Backend.service.interfaces;

import com.example.Backend.domain.Vehicle;
import com.example.Backend.dto.factory.FactoryProductionDTO;
import com.example.Backend.dto.heartbeat.HeartbeatDTO;
import com.example.Backend.dto.product.ProductionStatsDTO;
import com.example.Backend.dto.vehicle.TelemetryDTO;
import com.example.Backend.dto.vehicle.VehicleGraphDataDTO;
import com.example.Backend.dto.warehouse.TemperatureGraphDataDTO;
import com.example.Backend.dto.warehouse.WarehouseSectorTelemetryDTO;

import java.util.List;

public interface ISimulationService {
    void processTelemetry(TelemetryDTO dto);

    List<Vehicle> getOnlineVehicles();

    List<VehicleGraphDataDTO> getVehicleDistanceHistory(Long vehicleId, String period, String from, String to);
    void processHeartbeat(HeartbeatDTO dto);
    void processWarehouseTelemetry(WarehouseSectorTelemetryDTO dto);

    void processProduction(FactoryProductionDTO dto);
    ProductionStatsDTO getProductionHistory(Long factoryId, Long productId, String period, String from, String to);
    List<TemperatureGraphDataDTO> getSectorTemperatureHistory(Long warehouseId, Long sectorId, String period, String from, String to);
}
