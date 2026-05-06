package com.diplom.digital_shop.notification.service;

import com.diplom.digital_shop.notification.dto.NotificationResponse;
import com.diplom.digital_shop.notification.model.Notification;
import com.diplom.digital_shop.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    @Transactional
    public void sendPaymentNotification(Long userId, String email, Long orderId, BigDecimal amount) {
        String subject = "Оплата прошла успешно!";
        String content = String.format(
                "Здравствуйте!\n\nВаш платеж на сумму %.2f руб. для заказа №%d успешно обработан.\n\n" +
                        "Спасибо за покупку!\n\nС уважением,\nDigital Shop",
                amount, orderId
        );

        // Отправляем email
        emailService.sendSimpleEmail(email, subject, content);

        // Сохраняем в базу
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setUserEmail(email);
        notification.setType("PAYMENT_SUCCESS");
        notification.setSubject(subject);
        notification.setContent(content);
        notification.setRecipient(email);
        notification.setStatus("SENT");

        notificationRepository.save(notification);
        log.info("Уведомление об оплате сохранено для пользователя {}", userId);
    }

    @Transactional
    public void sendDeliveryNotification(Long userId, String email, Long orderId, String deliveryKey) {
        String subject = "Ваш товар готов к скачиванию!";
        String content = String.format(
                "Здравствуйте!\n\nВаш заказ №%d готов к использованию.\n\n" +
                        "Ключ активации: %s\n\n" +
                        "Спасибо за покупку!\n\nС уважением,\nDigital Shop",
                orderId, deliveryKey
        );

        // Отправляем email
        emailService.sendSimpleEmail(email, subject, content);

        // Сохраняем в базу
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setUserEmail(email);
        notification.setType("DELIVERY_SUCCESS");
        notification.setSubject(subject);
        notification.setContent(content);
        notification.setRecipient(email);
        notification.setStatus("SENT");

        notificationRepository.save(notification);
        log.info("Уведомление о доставке сохранено для пользователя {}", userId);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByUser(Long userId) {
        return notificationRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private NotificationResponse mapToResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setUserId(notification.getUserId());
        response.setUserEmail(notification.getUserEmail());
        response.setType(notification.getType());
        response.setSubject(notification.getSubject());
        response.setContent(notification.getContent());
        response.setStatus(notification.getStatus());
        response.setSentAt(notification.getSentAt());
        return response;
    }
}