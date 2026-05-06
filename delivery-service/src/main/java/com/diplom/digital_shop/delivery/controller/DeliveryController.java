package com.diplom.digital_shop.delivery.controller;

import com.diplom.digital_shop.delivery.dto.DeliveryResponse;
import com.diplom.digital_shop.delivery.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @GetMapping("/user/{userId}")
    public List<DeliveryResponse> getDeliveriesByUser(@PathVariable Long userId) {
        log.info("GET /api/deliveries/user/{}", userId);
        return deliveryService.getDeliveriesByUser(userId);
    }

    @GetMapping("/order/{orderId}")
    public DeliveryResponse getDeliveryByOrderId(@PathVariable Long orderId) {
        log.info("GET /api/deliveries/order/{}", orderId);
        return deliveryService.getDeliveryByOrderId(orderId);
    }
}