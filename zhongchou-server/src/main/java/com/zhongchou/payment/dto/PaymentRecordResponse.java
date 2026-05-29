package com.zhongchou.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentRecordResponse(
        Long id,
        String paymentNo,
        Long orderId,
        String channel,
        BigDecimal amount,
        String status,
        LocalDateTime paidAt,
        LocalDateTime createdAt
) {
}
