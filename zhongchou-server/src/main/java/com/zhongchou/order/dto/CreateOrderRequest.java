package com.zhongchou.order.dto;

import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
        @NotNull Long projectId,
        @NotNull Long rewardId,
        Long addressId,
        String remark
) {
}

