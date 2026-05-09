package com.workshop.dto;

import com.workshop.entity.User;
import com.workshop.entity.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;                    // 用户ID
    private String username;            // 用户名
    private String realName;            // 真实姓名
    private UserRole role;              // 角色
    private Boolean enabled;            // 是否启用
    private LocalDateTime createdAt;    // 创建时间

    /**
     * 从实体转换
     */
    public static UserDTO fromEntity(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .role(user.getRole())
                .enabled(user.getEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
