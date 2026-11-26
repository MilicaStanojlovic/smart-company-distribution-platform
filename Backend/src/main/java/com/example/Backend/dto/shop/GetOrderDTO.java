package com.example.Backend.dto.shop;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class GetOrderDTO {
    private Long id;
    private LocalDateTime orderDate;
    private String companyName;     // Naziv firme kojoj se dostavlja [cite: 85]
    private Double totalAmount;     // Ukupna cena fakture
    private String invoiceUrl;      // Link ka generisanom PDF dokumentu
    private List<ItemResponseDTO> items;
}

@Data
class OrderItemResponseDTO {
    private String productName;
    private Integer quantity;
    private Double priceAtOrder;    // Cena proizvoda u trenutku kupovine [cite: 64]
}