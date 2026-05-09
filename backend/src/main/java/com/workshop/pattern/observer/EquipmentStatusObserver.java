package com.workshop.pattern.observer;

import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;

/**
 * 设备状态观察者接口（观察者模式）
 * 当设备状态变更时，所有注册的观察者都会收到通知
 */
public interface EquipmentStatusObserver {

    /**
     * 设备状态变更回调
     * @param equipment 设备
     * @param oldStatus 旧状态
     * @param newStatus 新状态
     */
    void onStatusChanged(Equipment equipment, EquipmentStatus oldStatus, EquipmentStatus newStatus);
}
