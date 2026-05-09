package com.workshop.dto.user;

import com.workshop.entity.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 更新用户请求DTO
 */
@Data
public class UpdateUserRequest {

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    private UserRole role;

    private Boolean enabled;
}
