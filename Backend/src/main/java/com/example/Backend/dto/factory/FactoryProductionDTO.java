package com.example.Backend.dto.factory;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class FactoryProductionDTO {
    private Long factoryId;
    // key = productId, value = quantity
    private Map<Long, Integer> producedQuantities;
    private String status;  // ONLINE
}
