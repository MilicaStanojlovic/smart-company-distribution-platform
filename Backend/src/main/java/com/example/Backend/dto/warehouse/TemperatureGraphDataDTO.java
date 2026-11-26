package com.example.Backend.dto.warehouse;
public class TemperatureGraphDataDTO {
    private String label; // Vreme/Datum
    private Double value; // Prosečna temperatura

    public TemperatureGraphDataDTO(String label, Double value) {
        this.label = label;
        this.value = value;
    }
    // Getteri i Setteri
    public String getLabel() { return label; }
    public Double getValue() { return value; }
}