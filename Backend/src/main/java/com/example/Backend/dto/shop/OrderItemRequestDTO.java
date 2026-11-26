package com.example.Backend.dto.shop;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemRequestDTO {
    private Long productId;
    private Integer quantity; // Količina ne sme preći sumu zaliha u magacinima
}