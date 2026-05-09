package com.workshop.dto.equipment;

import com.workshop.entity.enums.EquipmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 设备状态变更请求
 */
@Data
public class EquipmentStatusChangeRequest {

    @NotNull(message = "目标状态不能为空")
    private EquipmentStatus status;

    private String reason;
}
