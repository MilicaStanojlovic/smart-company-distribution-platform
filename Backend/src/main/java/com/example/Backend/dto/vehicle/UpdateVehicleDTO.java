package com.example.Backend.dto.vehicle;

import com.example.Backend.domain.VehicleModel;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class UpdateVehicleDTO {

    private Long id;
    private Double maxWeight;
    private String licensePlate;

    private Long modelId;
    private List<MultipartFile> images;

    private List<String> retainedImages;

    public UpdateVehicleDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getMaxWeight() {
        return maxWeight;
    }

    public void setMaxWeight(Double maxWeight) {
        this.maxWeight = maxWeight;
    }

    public Long getModelId() {
        return modelId;
    }

    public void setModelId(Long modelId) {
        this.modelId = modelId;
    }


    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public List<MultipartFile> getImages() {
        return images;
    }

    public void setImages(List<MultipartFile> images) {
        this.images = images;
    }

    public List<String> getRetainedImages() {
        return retainedImages;
    }

    public void setRetainedImages(List<String> retainedImages) {
        this.retainedImages = retainedImages;
    }
}
