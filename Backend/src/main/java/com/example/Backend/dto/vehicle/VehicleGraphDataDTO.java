package com.example.Backend.dto.vehicle;

public class VehicleGraphDataDTO {
    private String label; // Vreme (npr. "2025-10-20")
    private Double value; // Distanca

    public VehicleGraphDataDTO(String label, Double value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() { return label; }
    public Double getValue() { return value; }
}