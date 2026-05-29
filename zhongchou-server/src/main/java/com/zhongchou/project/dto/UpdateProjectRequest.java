package com.zhongchou.project.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record UpdateProjectRequest(
        String title,
        String summary,
        String coverUrl,
        String detail,
        Long categoryId,
        BigDecimal targetAmount,
        LocalDateTime endTime,
        String status,
        List<RewardItem> rewards
) {
    public record RewardItem(
            Long id,
            String title,
            String description,
            BigDecimal amount,
            Integer totalQuantity,
            String deliveryTime
    ) {
    }
}
