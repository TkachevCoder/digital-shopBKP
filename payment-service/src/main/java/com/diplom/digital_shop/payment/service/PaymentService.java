package com.diplom.digital_shop.payment.service;

import com.diplom.digital_shop.payment.dto.PaymentRequest;
import com.diplom.digital_shop.payment.dto.PaymentResponse;
import com.diplom.digital_shop.payment.event.PaymentCompletedEvent;
import com.diplom.digital_shop.payment.model.Payment;
import com.diplom.digital_shop.payment.repository.PaymentRepository;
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
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        log.info("Создание платежа: orderId={}, userId={}, amount={}",
                request.getOrderId(), request.getUserId(), request.getAmount());

        // Создаем платеж
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setUserId(request.getUserId());
        payment.setAmount(request.getAmount());
        payment.setStatus("PENDING");
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setTransactionId(UUID.randomUUID().toString());

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Платеж создан с ID: {}", savedPayment.getId());

        // Симулируем обработку платежа (здесь будет вызов реального платежного шлюза)
        processPayment(savedPayment);

        return mapToResponse(savedPayment);
    }

    @Transactional
    public void processPayment(Payment payment) {
        // Симуляция обработки платежа
        try {
            log.info("Обработка платежа {}", payment.getId());

            // В реальном проекте здесь был бы вызов API платежной системы
            // Пока просто имитируем успешную оплату
            Thread.sleep(1000); // Симулируем задержку

            payment.setStatus("SUCCESS");
            paymentRepository.save(payment);
            log.info("Платеж {} успешно обработан", payment.getId());

            // Отправляем событие в Kafka
            PaymentCompletedEvent event = new PaymentCompletedEvent(
                    payment.getId(),
                    payment.getOrderId(),
                    payment.getUserId(),
                    payment.getAmount(),
                    payment.getStatus(),
                    payment.getTransactionId(),
                    LocalDateTime.now()
            );

            kafkaTemplate.send("payment-events", String.valueOf(payment.getOrderId()), event);
            log.info("Событие PaymentCompletedEvent отправлено в Kafka");

        } catch (Exception e) {
            log.error("Ошибка обработки платежа {}: {}", payment.getId(), e.getMessage());
            payment.setStatus("FAILED");
            paymentRepository.save(payment);
        }
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Платеж не найден для заказа: " + orderId));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByUser(Long userId) {
        return paymentRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setUserId(payment.getUserId());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setTransactionId(payment.getTransactionId());
        response.setCreatedAt(payment.getCreatedAt());
        response.setUpdatedAt(payment.getUpdatedAt());
        return response;
    }
}