package com.zhongchou.user.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateUserRequest(
        String nickname,
        String phone,
        String email,
        String role,
        String status
) {
}
