package com.diplom.digital_shop.delivery.consumer;

import com.diplom.digital_shop.delivery.event.PaymentCompletedEvent;
import com.diplom.digital_shop.delivery.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final DeliveryService deliveryService;

    @KafkaListener(topics = "payment-events", groupId = "delivery-service-group")
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        log.info("Получено событие об успешной оплате: orderId={}", event.getOrderId());

        if ("SUCCESS".equals(event.getStatus())) {
            deliveryService.processDelivery(event);
        } else {
            log.warn("Платеж не успешен, доставка не выполнена. Статус: {}", event.getStatus());
        }
    }
}