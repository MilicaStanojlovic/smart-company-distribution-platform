package com.example.Backend.service.interfaces;

import com.example.Backend.domain.Order;

public interface IEmailService {
    void sendActivationEmail(String email, String name, String token);
    void sendInvoicePdf(Order order);
}
