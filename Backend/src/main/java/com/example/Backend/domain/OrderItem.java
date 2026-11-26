package com.example.Backend.domain;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Product product;

    private Integer quantity;

    // Cena u trenutku naručivanja (Logika veb-šopa)
    private Double priceAtOrder;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;
}