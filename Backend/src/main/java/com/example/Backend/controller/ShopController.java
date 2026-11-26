package com.example.Backend.controller;

import com.example.Backend.dto.shop.OrderRequestDTO;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.Backend.service.interfaces.IOrderService; // Potrebno kreirati servis
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/shop")
@CrossOrigin(origins = "*")
public class ShopController {

    @Autowired
    private IOrderService orderService;

    // Zahtev 5.6: Kreiranje porudžbine, provera zaliha i PDF faktura
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/orders")
    public ResponseEntity<Void> placeOrder(@RequestBody OrderRequestDTO dto) {
        orderService.createOrder(dto);
        return ResponseEntity.ok().build();
    }
}