package com.diplom.digital_shop.gateway.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class FallbackController {

    @RequestMapping("/fallback/products")
    public Map<String, String> productFallback() {
        Map<String, String> response = new HashMap<>();
        response.put("error", "Сервис товаров временно недоступен");
        response.put("status", "503");
        return response;
    }

    @RequestMapping("/fallback/orders")
    public Map<String, String> orderFallback() {
        Map<String, String> response = new HashMap<>();
        response.put("error", "Сервис заказов временно недоступен");
        response.put("status", "503");
        return response;
    }

    @RequestMapping("/fallback/payments")
    public Map<String, String> paymentFallback() {
        Map<String, String> response = new HashMap<>();
        response.put("error", "Сервис платежей временно недоступен");
        response.put("status", "503");
        return response;
    }
}