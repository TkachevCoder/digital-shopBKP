package com.diplom.digital_shop.order.service;

import com.diplom.digital_shop.order.dto.OrderRequest;
import com.diplom.digital_shop.order.dto.OrderResponse;
import com.diplom.digital_shop.order.event.OrderCreatedEvent;
import com.diplom.digital_shop.order.model.Order;
import com.diplom.digital_shop.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // В реальном проекте здесь был бы вызов product-service для получения цены
    // Пока используем заглушку
    private BigDecimal getProductPrice(Long productId) {
        // TODO: Вызвать product-service через REST или получить из кэша
        return new BigDecimal("1999.00");
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Создание заказа: userId={}, productId={}, quantity={}",
                request.getUserId(), request.getProductId(), request.getQuantity());

        // Получаем цену товара
        BigDecimal price = getProductPrice(request.getProductId());
        BigDecimal totalPrice = price.multiply(BigDecimal.valueOf(request.getQuantity()));

        // Создаем заказ
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(totalPrice);
        order.setStatus("NEW");

        Order savedOrder = orderRepository.save(order);
        log.info("Заказ сохранен с ID: {}", savedOrder.getId());

        // Отправляем событие в Kafka
        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getUserId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getTotalPrice(),
                savedOrder.getCreatedAt(),
                savedOrder.getStatus()
        );

        kafkaTemplate.send("order-events", String.valueOf(savedOrder.getId()), event);
        log.info("Событие OrderCreatedEvent отправлено в Kafka");

        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUser(Long userId) {
        log.info("Поиск заказов пользователя: {}", userId);
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        log.info("Поиск заказа по ID: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Заказ не найден с id: " + id));
        return mapToResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, String status) {
        log.info("Обновление статуса заказа {} на {}", id, status);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Заказ не найден с id: " + id));

        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);

        return mapToResponse(updatedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private OrderResponse mapToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUserId());
        response.setProductId(order.getProductId());
        response.setQuantity(order.getQuantity());
        response.setTotalPrice(order.getTotalPrice());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        return response;
    }
}