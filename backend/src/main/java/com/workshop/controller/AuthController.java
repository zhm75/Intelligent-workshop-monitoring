package com.workshop.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.workshop.common.ApiResponse;
import com.workshop.dto.UserDTO;
import com.workshop.dto.auth.LoginRequest;
import com.workshop.dto.auth.LoginResponse;
import com.workshop.dto.auth.RegisterRequest;
import com.workshop.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录
     */
    @PostMapping("/auth/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("收到登录请求: username={}, password={}", request.getUsername(), request.getPassword() != null ? "***" : "null");
        try {
            LoginResponse response = authService.login(request);
            log.info("登录成功: username={}", request.getUsername());
            return ApiResponse.success("登录成功", response);
        } catch (Exception e) {
            log.error("登录失败: username={}, error={}", request.getUsername(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 用户登出
     */
    @PostMapping("/auth/logout")
    public ApiResponse<Void> logout() {
        StpUtil.logout();
        return ApiResponse.success("登出成功", null);
    }

    /**
     * 用户注册
     */
    @PostMapping("/auth/register")
    public ApiResponse<UserDTO> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success("注册成功", authService.register(request));
    }

    /**
     * 获取操作员列表
     */
    @GetMapping("/users/operators")
    public ApiResponse<List<UserDTO>> getOperators() {
        return ApiResponse.success(authService.getOperators());
    }

    /**
     * 修改当前用户密码
     */
    @PostMapping("/auth/change-password")
    public ApiResponse<Void> changePassword(@RequestParam String oldPassword, @RequestParam String newPassword) {
        log.info("用户修改密码");
        authService.changePassword(oldPassword, newPassword);
        return ApiResponse.success("密码修改成功", null);
    }
}
