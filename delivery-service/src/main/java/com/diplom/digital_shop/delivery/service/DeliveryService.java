package com.diplom.digital_shop.delivery.service;

import com.diplom.digital_shop.delivery.dto.DeliveryResponse;
import com.diplom.digital_shop.delivery.event.PaymentCompletedEvent;
import com.diplom.digital_shop.delivery.model.Delivery;
import com.diplom.digital_shop.delivery.repository.DeliveryRepository;
import com.diplom.digital_shop.notification.event.DeliveryCompletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public void processDelivery(PaymentCompletedEvent event) {
        log.info("Обработка доставки для заказа: {}", event.getOrderId());

        // Проверяем, не была ли уже доставка
        if (deliveryRepository.findByOrderId(event.getOrderId()).isPresent()) {
            log.warn("Доставка для заказа {} уже была выполнена", event.getOrderId());
            return;
        }

        // Генерируем ключ доставки
        String deliveryKey = generateDeliveryKey();

        // Создаем запись о доставке
        Delivery delivery = new Delivery();
        delivery.setOrderId(event.getOrderId());
        delivery.setUserId(event.getUserId());
        delivery.setDeliveryKey(deliveryKey);
        delivery.setStatus("SUCCESS");
        delivery.setDeliveryMethod("EMAIL");
        delivery.setDeliveredAt(LocalDateTime.now());

        deliveryRepository.save(delivery);
        log.info("Доставка создана: orderId={}, key={}", event.getOrderId(), deliveryKey);

        DeliveryCompletedEvent event2 = new DeliveryCompletedEvent(
                delivery.getId(),
                delivery.getOrderId(),
                delivery.getUserId(),
                delivery.getDeliveryKey(),
                delivery.getStatus(),
                delivery.getDeliveredAt()
        );

        kafkaTemplate.send("delivery-events", String.valueOf(delivery.getOrderId()), event2);
        log.info("Событие DeliveryCompletedEvent отправлено в Kafka");
    }

    private String generateDeliveryKey() {
        // Генерируем уникальный ключ активации
        return "KEY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void sendDeliveryEmail(Long userId, Long orderId, String key) {
        // В реальном проекте здесь была бы отправка email
        log.info("✉️ Отправлено письмо пользователю {}: Ваш ключ для заказа {} - {}", userId, orderId, key);
    }

    @Transactional(readOnly = true)
    public List<DeliveryResponse> getDeliveriesByUser(Long userId) {
        return deliveryRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DeliveryResponse getDeliveryByOrderId(Long orderId) {
        return deliveryRepository.findByOrderId(orderId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Доставка не найдена для заказа: " + orderId));
    }

    private DeliveryResponse mapToResponse(Delivery delivery) {
        DeliveryResponse response = new DeliveryResponse();
        response.setId(delivery.getId());
        response.setOrderId(delivery.getOrderId());
        response.setUserId(delivery.getUserId());
        response.setDeliveryKey(delivery.getDeliveryKey());
        response.setStatus(delivery.getStatus());
        response.setDeliveryMethod(delivery.getDeliveryMethod());
        response.setDeliveredAt(delivery.getDeliveredAt());
        response.setCreatedAt(delivery.getCreatedAt());
        return response;
    }
}