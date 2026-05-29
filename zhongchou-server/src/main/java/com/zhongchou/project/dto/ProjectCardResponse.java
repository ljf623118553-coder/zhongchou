package com.zhongchou.project.dto;

import java.math.BigDecimal;

public record ProjectCardResponse(
        Long id,
        String title,
        String summary,
        String categoryName,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        Integer supporterCount,
        String status
) {
}

