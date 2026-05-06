package com.diplom.digital_shop.payment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentRequest {

    @NotNull(message = "ID заказа обязателен")
    private Long orderId;

    @NotNull(message = "ID пользователя обязателен")
    private Long userId;

    @NotNull(message = "Сумма обязательна")
    @Positive(message = "Сумма должна быть больше 0")
    private BigDecimal amount;

    private String paymentMethod;
}