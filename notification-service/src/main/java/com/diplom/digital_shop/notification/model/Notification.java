package com.diplom.digital_shop.notification.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "user_email")
    private String userEmail;

    @Column(nullable = false)
    private String type;  // PAYMENT_SUCCESS, DELIVERY_SUCCESS, ORDER_CREATED

    @Column(nullable = false)
    private String subject;

    @Column(length = 2000)
    private String content;

    @Column(name = "recipient")
    private String recipient;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "status")
    private String status;  // SENT, FAILED

    @PrePersist
    protected void onCreate() {
        sentAt = LocalDateTime.now();
    }
}