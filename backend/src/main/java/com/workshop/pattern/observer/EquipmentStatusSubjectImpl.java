package com.workshop.pattern.observer;

import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 设备状态主题实现（观察者模式）
 * 维护观察者列表，状态变更时通知所有观察者
 */
@Slf4j
@Component
public class EquipmentStatusSubjectImpl implements EquipmentStatusSubject {

    private final List<EquipmentStatusObserver> observers = new ArrayList<>();

    @Override
    public void registerObserver(EquipmentStatusObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            log.info("注册设备状态观察者: {}", observer.getClass().getSimpleName());
        }
    }

    @Override
    public void removeObserver(EquipmentStatusObserver observer) {
        observers.remove(observer);
        log.info("移除设备状态观察者: {}", observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers(Equipment equipment, EquipmentStatus oldStatus, EquipmentStatus newStatus) {
        log.info("设备 {} 状态变更: {} -> {}", equipment.getCode(), oldStatus, newStatus);
        // 遍历通知所有观察者
        for (EquipmentStatusObserver observer : observers) {
            try {
                observer.onStatusChanged(equipment, oldStatus, newStatus);
            } catch (Exception e) {
                log.error("观察者处理异常: {}", e.getMessage(), e);
            }
        }
    }
}
