package com.example.Backend.dto.product;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductionStatsDTO implements Serializable {
    private Long periodTotal;
    private List<ProductionChartPointDTO> series;
}
