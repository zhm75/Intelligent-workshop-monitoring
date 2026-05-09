package com.workshop.pattern.factory;

import com.workshop.dto.equipment.EquipmentCreateRequest;
import com.workshop.entity.Equipment;

/**
 * 设备工厂接口（工厂方法模式）
 * 不同类型的设备由不同的工厂创建
 */
public interface EquipmentFactory {

    /**
     * 创建设备
     * @param request 创建请求
     * @return 设备实体
     */
    Equipment createEquipment(EquipmentCreateRequest request);
}
