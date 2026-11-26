package com.example.Backend.dto.product;


import com.example.Backend.domain.enums.ProductCategory;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class ProductRequestDTO {
    private String name;
    private String description;
    private MultipartFile image;
    private Double price;
    private Double weight;
    private ProductCategory category;
    private Boolean forSale;
    private Set<Long> factoryIds = new HashSet<>();
}
