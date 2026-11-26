package com.example.Backend.dto.warehouse;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WarehouseSectorTelemetryDTO {
    private Long warehouseId;
    private Long sectorId;
    private String sectorName;
    private Double temperature;
    private String status; // npr "ONLINE"
}