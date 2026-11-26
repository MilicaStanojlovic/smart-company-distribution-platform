package com.example.Backend.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders") // 'order' je rezervisana reč u SQL-u, pa koristimo 'orders'
@Data
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime orderDate;

    private Double totalAmount;

    // Putanja do PDF fajla na serveru ili S3 pošto se šalje na email
    private String invoicePath;

    // Kupac koji je kreirao porudžbinu (Povezuješ sa tvojim Student 2 zadatkom 5.3)
    @ManyToOne
    private Person customer;  // bilo User

    // Firma u koju se proizvodi dostavljaju (Zahtev 5.6)
    @ManyToOne
    private Company deliveryCompany;

    // Stavke porudžbine
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;
}