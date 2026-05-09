package com.workshop.config;

import com.workshop.constant.PermissionConstants;
import com.workshop.entity.enums.UserRole;

import java.util.*;

/**
 * 角色权限映射配置
 * 定义每个角色拥有的权限列表
 */
public class RolePermissionConfig {

    private static final Map<UserRole, List<String>> ROLE_PERMISSIONS = new EnumMap<>(UserRole.class);

    static {
        // ADMIN拥有所有权限
        ROLE_PERMISSIONS.put(UserRole.ADMIN, Arrays.asList(
                // 用户管理权限
                PermissionConstants.USER_VIEW,
                PermissionConstants.USER_CREATE,
                PermissionConstants.USER_UPDATE,
                PermissionConstants.USER_DELETE,
                // 设备管理权限
                PermissionConstants.EQUIPMENT_VIEW,
                PermissionConstants.EQUIPMENT_CREATE,
                PermissionConstants.EQUIPMENT_UPDATE,
                PermissionConstants.EQUIPMENT_DELETE,
                PermissionConstants.EQUIPMENT_STATUS,
                // 工单管理权限
                PermissionConstants.WORKORDER_VIEW,
                PermissionConstants.WORKORDER_CREATE,
                PermissionConstants.WORKORDER_DISPATCH,
                PermissionConstants.WORKORDER_START,
                PermissionConstants.WORKORDER_COMPLETE,
                PermissionConstants.WORKORDER_CANCEL,
                // 报表权限
                PermissionConstants.REPORT_VIEW,
                // 仪表盘权限
                PermissionConstants.DASHBOARD_VIEW
        ));

        // MANAGER权限：设备管理（除删除）、工单全部、报表查看
        ROLE_PERMISSIONS.put(UserRole.MANAGER, Arrays.asList(
                // 设备管理权限（无删除）
                PermissionConstants.EQUIPMENT_VIEW,
                PermissionConstants.EQUIPMENT_CREATE,
                PermissionConstants.EQUIPMENT_UPDATE,
                PermissionConstants.EQUIPMENT_STATUS,
                // 工单管理权限（全部）
                PermissionConstants.WORKORDER_VIEW,
                PermissionConstants.WORKORDER_CREATE,
                PermissionConstants.WORKORDER_DISPATCH,
                PermissionConstants.WORKORDER_START,
                PermissionConstants.WORKORDER_COMPLETE,
                PermissionConstants.WORKORDER_CANCEL,
                // 报表权限
                PermissionConstants.REPORT_VIEW,
                // 仪表盘权限
                PermissionConstants.DASHBOARD_VIEW
        ));

        // OPERATOR权限：设备查看和状态变更、工单查看和执行
        ROLE_PERMISSIONS.put(UserRole.OPERATOR, Arrays.asList(
                // 设备管理权限（仅查看和状态变更）
                PermissionConstants.EQUIPMENT_VIEW,
                PermissionConstants.EQUIPMENT_STATUS,
                // 工单管理权限（查看、开始、完成）
                PermissionConstants.WORKORDER_VIEW,
                PermissionConstants.WORKORDER_START,
                PermissionConstants.WORKORDER_COMPLETE,
                // 仪表盘权限
                PermissionConstants.DASHBOARD_VIEW
        ));
    }

    /**
     * 根据角色获取权限列表
     * @param role 用户角色
     * @return 权限代码列表
     */
    public static List<String> getPermissions(UserRole role) {
        return ROLE_PERMISSIONS.getOrDefault(role, Collections.emptyList());
    }

    /**
     * 检查角色是否拥有指定权限
     * @param role 用户角色
     * @param permission 权限代码
     * @return 是否拥有权限
     */
    public static boolean hasPermission(UserRole role, String permission) {
        List<String> permissions = getPermissions(role);
        return permissions.contains(permission);
    }

    private RolePermissionConfig() {
        // 私有构造函数，防止实例化
    }
}
