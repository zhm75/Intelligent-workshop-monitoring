package com.workshop.pattern.observer;

import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;

/**
 * 设备状态主题接口（观察者模式）
 * 管理观察者的注册、移除和通知
 */
public interface EquipmentStatusSubject {

    // 注册观察者
    void registerObserver(EquipmentStatusObserver observer);

    // 移除观察者
    void removeObserver(EquipmentStatusObserver observer);

    // 通知所有观察者
    void notifyObservers(Equipment equipment, EquipmentStatus oldStatus, EquipmentStatus newStatus);
}
