package com.workshop.dto.equipment;

import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.entity.enums.EquipmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentDTO {

    private Long id;                        // 设备ID
    private String code;                    // 设备编号
    private String name;                    // 设备名称
    private EquipmentType type;             // 设备类型
    private EquipmentStatus status;         // 设备状态
    private String location;                // 位置
    private BigDecimal temperature;         // 温度
    private Integer runningHours;           // 运行时长
    private Integer todayOutput;            // 今日产量
    private LocalDateTime lastMaintenance;  // 上次维护时间
    private LocalDateTime createdAt;        // 创建时间
    private LocalDateTime updatedAt;        // 更新时间

    /**
     * 从实体转换
     */
    public static EquipmentDTO fromEntity(Equipment equipment) {
        return EquipmentDTO.builder()
                .id(equipment.getId())
                .code(equipment.getCode())
                .name(equipment.getName())
                .type(equipment.getType())
                .status(equipment.getStatus())
                .location(equipment.getLocation())
                .temperature(equipment.getTemperature())
                .runningHours(equipment.getRunningHours())
                .todayOutput(equipment.getTodayOutput())
                .lastMaintenance(equipment.getLastMaintenance())
                .createdAt(equipment.getCreatedAt())
                .updatedAt(equipment.getUpdatedAt())
                .build();
    }
}
