package com.diplom.digital_shop.order.controller;

import com.diplom.digital_shop.order.dto.OrderRequest;
import com.diplom.digital_shop.order.dto.OrderResponse;
import com.diplom.digital_shop.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody OrderRequest request) {
        log.info("POST /api/orders - создание заказа");
        return orderService.createOrder(request);
    }

    @GetMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public List<OrderResponse> getOrdersByUser(@PathVariable Long userId) {
        log.info("GET /api/orders/user/{} - заказы пользователя", userId);
        return orderService.getOrdersByUser(userId);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponse getOrderById(@PathVariable Long id) {
        log.info("GET /api/orders/{} - заказ по ID", id);
        return orderService.getOrderById(id);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<OrderResponse> getAllOrders() {
        log.info("GET /api/orders - все заказы");
        return orderService.getAllOrders();
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponse updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        log.info("PATCH /api/orders/{}/status?status={} - обновление статуса", id, status);
        return orderService.updateOrderStatus(id, status);
    }
}