package com.workshop.entity.enums;

import lombok.Getter;

/**
 * 设备状态枚举
 * RUNNING-运行中 IDLE-空闲 FAULT-故障 MAINTENANCE-维护中
 */
@Getter
public enum EquipmentStatus {
    RUNNING("运行中"),
    IDLE("空闲"),
    FAULT("故障"),
    MAINTENANCE("维护中");

    private final String description;

    EquipmentStatus(String description) {
        this.description = description;
    }
}
