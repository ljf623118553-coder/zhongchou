package com.zhongchou.user.dto;

public record UpdateProfileRequest(
        String nickname,
        String phone,
        String email,
        String avatarUrl
) {
}
