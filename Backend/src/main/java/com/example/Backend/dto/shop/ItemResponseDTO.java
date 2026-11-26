package com.example.Backend.dto.shop;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemResponseDTO {
    private String productName;
    private Integer quantity;
    private Double price;
}
