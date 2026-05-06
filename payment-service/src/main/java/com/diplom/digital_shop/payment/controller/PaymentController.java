package com.diplom.digital_shop.payment.controller;

import com.diplom.digital_shop.payment.dto.PaymentRequest;
import com.diplom.digital_shop.payment.dto.PaymentResponse;
import com.diplom.digital_shop.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest request) {
        log.info("POST /api/payments - создание платежа");
        return paymentService.createPayment(request);
    }

    @GetMapping("/order/{orderId}")
    @ResponseStatus(HttpStatus.OK)
    public PaymentResponse getPaymentByOrderId(@PathVariable Long orderId) {
        log.info("GET /api/payments/order/{} - платеж по заказу", orderId);
        return paymentService.getPaymentByOrderId(orderId);
    }

    @GetMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public List<PaymentResponse> getPaymentsByUser(@PathVariable Long userId) {
        log.info("GET /api/payments/user/{} - платежи пользователя", userId);
        return paymentService.getPaymentsByUser(userId);
    }
}