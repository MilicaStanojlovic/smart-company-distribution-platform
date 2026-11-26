package com.example.Backend.dto.warehouse;

import lombok.Data;

@Data
public class WarehouseSectorDTO {
    private Long id;          // null za novi
    private String name;
    private String description;
    private Double lastTemperature;
    private boolean toDelete; // true ako brišeš postojećeg pri update-u
}
