package com.example.Backend.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(indexes = {
        @Index(name = "idx_production_lookup", columnList = "factoryId, productId")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FactoryProduction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private Long version;
    private Long factoryId;
    private Long productId;
    private Integer quantity;
    private LocalDateTime productionTime;
    @Override
    public String toString() {
        return String.format(
                "FactoryProduction -> Factory: %d | Product: %d | Quantity: %d | Time: %s",
                factoryId,
                productId,
                quantity,
                productionTime
        );
    }
}
