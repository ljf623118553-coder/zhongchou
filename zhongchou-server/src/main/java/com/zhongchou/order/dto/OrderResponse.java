package com.zhongchou.order.dto;

import java.math.BigDecimal;

public record OrderResponse(
        Long id,
        String orderNo,
        Long projectId,
        Long rewardId,
        BigDecimal amount,
        String status
) {
}

