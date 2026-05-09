package com.workshop.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.entity.enums.EquipmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备实体
 * 存储车间设备信息，包括实时运行数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("equipment")
public class Equipment {

    @TableId(type = IdType.AUTO)
    private Long id;                    // 设备ID

    private String code;                // 设备编号（唯一）

    private String name;                // 设备名称

    private EquipmentType type;         // 设备类型

    private EquipmentStatus status;     // 运行状态

    private String location;            // 设备位置

    private BigDecimal temperature;     // 当前温度（模拟数据）

    private Integer runningHours;       // 累计运行时长

    private Integer todayOutput;        // 今日产量

    private LocalDateTime lastMaintenance;  // 上次维护时间

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
