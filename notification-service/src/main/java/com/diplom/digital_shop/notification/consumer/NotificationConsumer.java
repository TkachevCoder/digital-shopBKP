package com.diplom.digital_shop.notification.consumer;

import com.diplom.digital_shop.notification.event.DeliveryCompletedEvent;
import com.diplom.digital_shop.notification.event.PaymentCompletedEvent;
import com.diplom.digital_shop.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "payment-events", groupId = "notification-service-group")
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        log.info("Получено событие об оплате для уведомления: orderId={}", event.getOrderId());

        if ("SUCCESS".equals(event.getStatus())) {
            // В реальном проекте email пользователя нужно получить из User Service
            String userEmail = "user" + event.getUserId() + "@example.com";

            notificationService.sendPaymentNotification(
                    event.getUserId(),
                    userEmail,
                    event.getOrderId(),
                    event.getAmount()
            );
        }
    }

    @KafkaListener(topics = "delivery-events", groupId = "notification-service-group")
    public void handleDeliveryCompleted(DeliveryCompletedEvent event) {
        log.info("Получено событие о доставке для уведомления: orderId={}", event.getOrderId());

        if ("SUCCESS".equals(event.getStatus())) {
            String userEmail = "user" + event.getUserId() + "@example.com";

            notificationService.sendDeliveryNotification(
                    event.getUserId(),
                    userEmail,
                    event.getOrderId(),
                    event.getDeliveryKey()
            );
        }
    }
}