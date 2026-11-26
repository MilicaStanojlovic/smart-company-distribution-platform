package com.example.Backend.dto.shop;

import lombok.Data;
import java.util.List;

@Data
public class OrderRequestDTO {
    private Long customerId;    // ID kupca koji poručuje
    private Long companyId;     // ID firme u koju se dostavlja [cite: 85]
    private List<OrderItemRequestDTO> items; // Lista proizvoda i količina
}