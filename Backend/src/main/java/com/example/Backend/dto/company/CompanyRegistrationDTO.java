package com.example.Backend.dto.company;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Data
public class CompanyRegistrationDTO {
    private String name;
    private String address;

    // Ovo odgovara onom nizu ID-jeva sa frontenda
    private List<Long> locationIds;

    // Fajlovi direktno u DTO-u
    private MultipartFile[] images;
    private MultipartFile[] documents;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<Long> getLocationIds() {
        return locationIds;
    }

    public void setLocationIds(List<Long> locationIds) {
        this.locationIds = locationIds;
    }

    public MultipartFile[] getImages() {
        return images;
    }

    public void setImages(MultipartFile[] images) {
        this.images = images;
    }

    public MultipartFile[] getDocuments() {
        return documents;
    }

    public void setDocuments(MultipartFile[] documents) {
        this.documents = documents;
    }
}
