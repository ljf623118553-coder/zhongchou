package com.zhongchou.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CreateProjectRequest(
        @NotBlank String title,
        @NotBlank String summary,
        String coverUrl,
        String detail,
        Long categoryId,
        @NotNull BigDecimal targetAmount,
        @NotNull LocalDateTime endTime,
        List<RewardItem> rewards
) {
    public record RewardItem(
            @NotBlank String title,
            @NotBlank String description,
            @NotNull BigDecimal amount,
            Integer totalQuantity,
            String deliveryTime
    ) {
    }
}
