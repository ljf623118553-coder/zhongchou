package com.zhongchou.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderDetailResponse(
        Long id,
        String orderNo,
        Long userId,
        Long projectId,
        String projectTitle,
        Long rewardId,
        String rewardTitle,
        BigDecimal amount,
        String status,
        String remark,
        LocalDateTime paidAt,
        LocalDateTime createdAt
) {
}
