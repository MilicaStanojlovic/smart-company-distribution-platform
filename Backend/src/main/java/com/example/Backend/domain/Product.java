package com.example.Backend.domain;

import com.example.Backend.domain.enums.ProductCategory;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "products", indexes = {
        @Index(name = "idx_product_name", columnList = "name"),
        @Index(name = "idx_product_category", columnList = "category")
})
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private Long version;
    @Column
    private String name;
    @Column
    private String description;
    @Column
    private String imageUrl;
    @Column
    private Double price;
    @Column
    private Double weight;
    @Enumerated(EnumType.STRING)
    private ProductCategory category;
    @Column(nullable = false)
    private Boolean forSale;
    @ManyToMany
    @JoinTable(
            name = "product_factories",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "factory_id")
    )
    private Set<Factory> factories = new HashSet<>();

}