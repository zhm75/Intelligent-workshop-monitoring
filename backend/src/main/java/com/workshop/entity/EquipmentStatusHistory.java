package com.workshop.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.workshop.entity.enums.EquipmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 设备状态历史实体
 * 记录设备每次状态变更，用于追溯和统计
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("equipment_status_history")
public class EquipmentStatusHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long equipmentId;           // 设备ID

    private EquipmentStatus oldStatus;  // 变更前状态

    private EquipmentStatus newStatus;  // 变更后状态

    private String reason;              // 变更原因

    private Long operatorId;            // 操作人ID

    private String operatorName;        // 操作人姓名

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime changedAt;    // 变更时间
}
