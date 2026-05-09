package com.workshop.entity.enums;

import lombok.Getter;

/**
 * 用户角色枚举
 * ADMIN-管理员 OPERATOR-操作员 MANAGER-管理者
 */
@Getter
public enum UserRole {
    ADMIN("管理员"),
    OPERATOR("操作员"),
    MANAGER("管理者");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }
}
