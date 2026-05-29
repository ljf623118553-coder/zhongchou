package com.zhongchou.user.dto;

public record LoginResponse(
        Long userId,
        String username,
        String nickname,
        String role,
        String token
) {
}

