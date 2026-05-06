package com.diplom.digital_shop.delivery.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DeliveryResponse {
    private Long id;
    private Long orderId;
    private Long userId;
    private String deliveryKey;
    private String status;
    private String deliveryMethod;
    private LocalDateTime deliveredAt;
    private LocalDateTime createdAt;
}