package com.workshop.entity.enums;

import lombok.Getter;

/**
 * 设备类型枚举
 * 支持4种设备类型，通过工厂模式创建
 */
@Getter
public enum EquipmentType {
    CNC_MACHINE("数控机床"),
    ASSEMBLY_LINE("装配线"),
    WELDING_ROBOT("焊接机器人"),
    PACKAGING_MACHINE("包装机");

    private final String description;

    EquipmentType(String description) {
        this.description = description;
    }
}
