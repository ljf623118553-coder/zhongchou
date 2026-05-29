package com.zhongchou.user.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank String username,
        @NotBlank String password,
        String nickname,
        String phone,
        String email
) {
}
