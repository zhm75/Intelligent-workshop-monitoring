package com.workshop.dto.equipment;

import com.workshop.entity.enums.EquipmentStatus;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 设备更新请求
 */
@Data
public class EquipmentUpdateRequest {

    @Size(max = 100, message = "设备名称长度不能超过100")
    private String name;

    @Size(max = 100, message = "设备位置长度不能超过100")
    private String location;

    private EquipmentStatus status;
}
