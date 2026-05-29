package com.zhongchou.user.dto;

public record UserInfoResponse(
        Long id,
        String username,
        String nickname,
        String phone,
        String email,
        String avatarUrl,
        String role,
        String status
) {
}
