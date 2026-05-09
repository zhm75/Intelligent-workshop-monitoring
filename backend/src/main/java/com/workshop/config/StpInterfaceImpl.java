package com.workshop.config;

import cn.dev33.satoken.stp.StpInterface;
import com.workshop.entity.User;
import com.workshop.entity.enums.UserRole;
import com.workshop.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sa-Token权限接口实现
 * 提供用户权限和角色的查询功能
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class StpInterfaceImpl implements StpInterface {

    private final UserMapper userMapper;

    /**
     * 获取用户权限列表
     * @param loginId 用户ID
     * @param loginType 登录类型
     * @return 权限代码列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 获取用户角色
        UserRole role = getUserRole(loginId);
        if (role == null) {
            return Collections.emptyList();
        }
        // 根据角色获取权限列表
        return RolePermissionConfig.getPermissions(role);
    }

    /**
     * 获取用户角色列表
     * @param loginId 用户ID
     * @param loginType 登录类型
     * @return 角色代码列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        UserRole role = getUserRole(loginId);
        if (role == null) {
            return Collections.emptyList();
        }
        List<String> roles = new ArrayList<>();
        roles.add(role.name());
        return roles;
    }

    /**
     * 根据登录ID获取用户角色
     * @param loginId 用户ID
     * @return 用户角色，如果用户不存在则返回null
     */
    private UserRole getUserRole(Object loginId) {
        try {
            Long userId = Long.parseLong(loginId.toString());
            User user = userMapper.selectById(userId);
            if (user != null && user.getEnabled()) {
                return user.getRole();
            }
        } catch (NumberFormatException e) {
            log.error("无效的用户ID: {}", loginId);
        }
        return null;
    }
}
