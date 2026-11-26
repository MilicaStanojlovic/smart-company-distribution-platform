package com.example.Backend.dto.warehouse;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class WarehouseCreateUpdateDTO {
    private String name;
    private String address;

    // ID Location entiteta koji korisnik izabere (država + grad + lat/lon)
    private Long locationId;

    // JSON string sa sektorima (npr. lista objekata), parsiraš u servisu
    private String sectorsJson;

    // Slike magacina
    private MultipartFile[] images;
}
