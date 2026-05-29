package com.zhongchou.project.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProjectDetailResponse(
        Long id,
        Long creatorId,
        String creatorName,
        String title,
        String summary,
        String coverUrl,
        String detail,
        Long categoryId,
        String categoryName,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        Integer supporterCount,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String status,
        List<RewardInfo> rewards
) {
    public record RewardInfo(
            Long id,
            String title,
            String description,
            BigDecimal amount,
            Integer totalQuantity,
            Integer remainingQuantity,
            String deliveryTime
    ) {
    }
}
