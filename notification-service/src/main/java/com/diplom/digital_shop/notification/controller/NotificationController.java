package com.diplom.digital_shop.notification.controller;

import com.diplom.digital_shop.notification.dto.NotificationResponse;
import com.diplom.digital_shop.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/user/{userId}")
    public List<NotificationResponse> getNotificationsByUser(@PathVariable Long userId) {
        log.info("GET /api/notifications/user/{}", userId);
        return notificationService.getNotificationsByUser(userId);
    }
}