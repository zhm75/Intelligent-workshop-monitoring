package com.workshop.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.workshop.common.ApiResponse;
import com.workshop.dto.UserDTO;
import com.workshop.dto.user.CreateUserRequest;
import com.workshop.dto.user.UpdateUserRequest;
import com.workshop.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 * 提供用户的增删改查功能，仅管理员可访问
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@SaCheckRole("ADMIN")  // 用户管理仅限管理员访问
public class UserController {

    private final UserService userService;

    /**
     * 获取所有用户列表
     */
    @GetMapping
    public ApiResponse<List<UserDTO>> getAllUsers() {
        return ApiResponse.success(userService.getAllUsers());
    }

    /**
     * 根据ID获取用户详情
     */
    @GetMapping("/{id}")
    public ApiResponse<UserDTO> getUserById(@PathVariable Long id) {
        return ApiResponse.success(userService.getUserById(id));
    }

    /**
     * 创建新用户
     */
    @PostMapping
    public ApiResponse<UserDTO> createUser(@Valid @RequestBody CreateUserRequest request) {
        log.info("创建用户: username={}", request.getUsername());
        return ApiResponse.success("创建成功", userService.createUser(request));
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public ApiResponse<UserDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        log.info("更新用户: id={}", id);
        return ApiResponse.success("更新成功", userService.updateUser(id, request));
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        log.info("删除用户: id={}", id);
        userService.deleteUser(id);
        return ApiResponse.success("删除成功", null);
    }

    /**
     * 启用/禁用用户
     */
    @PutMapping("/{id}/status")
    public ApiResponse<UserDTO> toggleUserStatus(@PathVariable Long id, @RequestParam Boolean enabled) {
        log.info("切换用户状态: id={}, enabled={}", id, enabled);
        return ApiResponse.success(userService.toggleUserStatus(id, enabled));
    }

    /**
     * 重置用户密码
     */
    @PostMapping("/{id}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        log.info("重置用户密码: id={}", id);
        userService.resetPassword(id, newPassword);
        return ApiResponse.success("密码重置成功", null);
    }
}
