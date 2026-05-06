package com.diplom.digital_shop.notification.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryCompletedEvent {
    private Long deliveryId;
    private Long orderId;
    private Long userId;
    private String deliveryKey;
    private String status;
    private LocalDateTime deliveredAt;
}