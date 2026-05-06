package com.diplom.digital_shop.notification.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationResponse {
    private Long id;
    private Long userId;
    private String userEmail;
    private String type;
    private String subject;
    private String content;
    private String status;
    private LocalDateTime sentAt;
}