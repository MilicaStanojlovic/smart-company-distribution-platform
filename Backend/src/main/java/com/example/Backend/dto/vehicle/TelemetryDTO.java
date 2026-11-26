package com.example.Backend.dto.vehicle;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class TelemetryDTO {
    private Long vehicleId;

    @JsonProperty("latitude")
    private Double latitude;

    @JsonProperty("longitude")
    private Double longitude;

    private Double speed;
    private Double distanceTraveled; // u ovom putovanju
    private String status; // "DRIVING", "STOPPED"
}
