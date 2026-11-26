package com.example.Backend.dto.vehicle;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class VehicleRequestDTO {
    private String licensePlate;
    private Double maxWeight;
    private Long modelId;
    private MultipartFile[] images;
}