package com.example.Backend.dto.product;

import com.example.Backend.domain.enums.ProductCategory;
import com.example.Backend.dto.factory.FactoryOptionDTO;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class ProductResponseDTO implements Serializable {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private Double price;
    private Double weight;
    private ProductCategory category;
    private Boolean forSale;
    private Set<FactoryOptionDTO> factories = new HashSet<>();
    private Integer totalProduced;
}
