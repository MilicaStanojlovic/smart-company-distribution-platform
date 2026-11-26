package com.example.Backend.dto.warehouse;

import lombok.Data;

import java.util.List;

@Data
public class GetWarehouseDTO {
    private Long id;
    private String name;
    private String address;

    private String country;
    private String city;
    private Boolean isOnline;
    private List<String> pictureUrls;
    private List<WarehouseSectorDTO> sectors;
}
