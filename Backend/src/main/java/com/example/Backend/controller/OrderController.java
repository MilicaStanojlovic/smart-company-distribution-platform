package com.example.Backend.controller;

import com.example.Backend.domain.UserAccount;
import com.example.Backend.dto.shop.GetOrderDTO;
import com.example.Backend.dto.user.UserDTO;
import com.example.Backend.service.AccountService;
import com.example.Backend.service.interfaces.IOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {
    @Autowired
    private IOrderService orderService;
    @Autowired
    private UserController userController;

    @Autowired
    private AccountService accountService;
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Page<GetOrderDTO>> getOrdersForCustomer(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size
    ) {

        return ResponseEntity.ok(
                orderService.getOrdersForCustomer(
                        search,
                        page,
                        size
                )
        );
    }

    // Order details
    @GetMapping("/{id}")
    public ResponseEntity<GetOrderDTO> getOrder(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                orderService.getOrder(id)
        );
    }
}
