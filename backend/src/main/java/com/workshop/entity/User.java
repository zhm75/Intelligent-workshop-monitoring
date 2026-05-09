package com.workshop.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.workshop.entity.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户实体
 * 存储系统用户信息，包括管理员、操作员、管理者
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;            // 用户ID

    private String username;    // 登录用户名

    private String password;    // 密码（BCrypt加密）

    private String realName;    // 真实姓名

    private UserRole role;      // 角色：ADMIN/OPERATOR/MANAGER

    private Boolean enabled;    // 是否启用

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;    // 创建时间（自动填充）

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;    // 更新时间（自动填充）
}
