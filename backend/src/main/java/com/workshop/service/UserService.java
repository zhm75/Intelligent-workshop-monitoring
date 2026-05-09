package com.workshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.workshop.dto.UserDTO;
import com.workshop.dto.user.CreateUserRequest;
import com.workshop.dto.user.UpdateUserRequest;
import com.workshop.entity.User;
import com.workshop.exception.BusinessException;
import com.workshop.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理服务
 * 提供用户的增删改查功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 获取所有用户列表
     */
    public List<UserDTO> getAllUsers() {
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>().orderByDesc(User::getCreatedAt));
        return users.stream()
                .map(UserDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取用户
     */
    public UserDTO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return UserDTO.fromEntity(user);
    }

    /**
     * 创建新用户
     */
    @Transactional
    public UserDTO createUser(CreateUserRequest request) {
        // 检查用户名是否已存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 创建用户
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .realName(request.getRealName())
                .role(request.getRole())
                .enabled(true)
                .build();

        userMapper.insert(user);
        log.info("创建用户成功: {}", user.getUsername());

        return UserDTO.fromEntity(user);
    }

    /**
     * 更新用户信息
     */
    @Transactional
    public UserDTO updateUser(Long id, UpdateUserRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 更新字段
        user.setRealName(request.getRealName());
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        if (request.getEnabled() != null) {
            user.setEnabled(request.getEnabled());
        }

        userMapper.updateById(user);
        log.info("更新用户成功: {}", user.getUsername());

        return UserDTO.fromEntity(user);
    }

    /**
     * 删除用户
     */
    @Transactional
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 不允许删除admin用户
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("不能删除管理员账号");
        }

        userMapper.deleteById(id);
        log.info("删除用户成功: {}", user.getUsername());
    }

    /**
     * 启用/禁用用户
     */
    @Transactional
    public UserDTO toggleUserStatus(Long id, Boolean enabled) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 不允许禁用admin用户
        if ("admin".equals(user.getUsername()) && !enabled) {
            throw new BusinessException("不能禁用管理员账号");
        }

        user.setEnabled(enabled);
        userMapper.updateById(user);
        log.info("切换用户状态: username={}, enabled={}", user.getUsername(), enabled);

        return UserDTO.fromEntity(user);
    }

    /**
     * 重置用户密码
     */
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("密码长度不能少于6位");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        log.info("重置用户密码成功: {}", user.getUsername());
    }
}
