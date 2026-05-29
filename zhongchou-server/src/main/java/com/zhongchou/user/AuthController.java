package com.zhongchou.user;

import com.zhongchou.common.ApiResponse;
import com.zhongchou.user.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(userService.login(request));
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request);
        return ApiResponse.success();
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        userService.logout();
        return ApiResponse.success();
    }

    @GetMapping("/me")
    public ApiResponse<UserInfoResponse> me() {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        return ApiResponse.success(userService.getUserInfo(userId));
    }

    @PutMapping("/profile")
    public ApiResponse<Void> updateProfile(@RequestBody UpdateProfileRequest request) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        userService.updateProfile(userId, request);
        return ApiResponse.success();
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        userService.changePassword(userId, request);
        return ApiResponse.success();
    }
}
