package com.zhongchou.payment.dto;

public record MockPayResponse(
        String paymentNo,
        Long orderId,
        String paymentStatus,
        String orderStatus
) {
}

