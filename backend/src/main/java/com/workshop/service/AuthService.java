package com.workshop.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.workshop.dto.UserDTO;
import com.workshop.dto.auth.LoginRequest;
import com.workshop.dto.auth.LoginResponse;
import com.workshop.dto.auth.RegisterRequest;
import com.workshop.entity.User;
import com.workshop.entity.enums.UserRole;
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
 * 认证服务
 * 处理用户登录、注册、JWT令牌生成
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户登录
     * 验证用户名密码，使用Sa-Token登录
     */
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证密码
        log.debug("验证密码: 输入密码={}, 数据库哈希={}", request.getPassword(), user.getPassword());
        boolean matches = passwordEncoder.matches(request.getPassword(), user.getPassword());
        log.debug("密码验证结果: {}", matches);
        
        if (!matches) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!user.getEnabled()) {
            throw new BusinessException("账号已被禁用");
        }

        // Sa-Token 登录，存储用户信息到Session
        StpUtil.login(user.getId());
        StpUtil.getSession().set("user", user);
        StpUtil.getSession().set("role", user.getRole().name());
        
        String token = StpUtil.getTokenValue();
        log.info("用户登录成功: {}", user.getUsername());

        return LoginResponse.builder()
                .token(token)
                .user(UserDTO.fromEntity(user))
                .build();
    }

    /**
     * 用户注册
     * 默认角色为操作员
     */
    @Transactional
    public UserDTO register(RegisterRequest request) {
        // 检查用户名是否存在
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
                .role(UserRole.OPERATOR)
                .enabled(true)
                .build();

        userMapper.insert(user);
        log.info("用户注册成功: {}", user.getUsername());

        return UserDTO.fromEntity(user);
    }

    /**
     * 获取所有操作员
     * 用于工单派发时选择操作员
     */
    public List<UserDTO> getOperators() {
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getEnabled, true)
                        .in(User::getRole, UserRole.OPERATOR, UserRole.MANAGER));
        return users.stream()
                .map(UserDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 修改当前用户密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        // 获取当前登录用户
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userMapper.selectById(userId);
        
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        // 验证新密码
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("新密码长度不能少于6位");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        log.info("用户修改密码成功: {}", user.getUsername());
    }
}
