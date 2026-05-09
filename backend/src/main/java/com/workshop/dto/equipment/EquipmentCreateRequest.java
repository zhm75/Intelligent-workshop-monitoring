package com.workshop.dto.equipment;

import com.workshop.entity.enums.EquipmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 设备创建请求
 */
@Data
public class EquipmentCreateRequest {

    @NotBlank(message = "设备编号不能为空")
    @Size(max = 50, message = "设备编号长度不能超过50")
    private String code;

    @NotBlank(message = "设备名称不能为空")
    @Size(max = 100, message = "设备名称长度不能超过100")
    private String name;

    @NotNull(message = "设备类型不能为空")
    private EquipmentType type;

    @Size(max = 100, message = "设备位置长度不能超过100")
    private String location;
}
