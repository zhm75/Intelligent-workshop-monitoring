package com.workshop.pattern.observer;

import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 状态历史记录观察者 - 记录设备状态变更历史
 * 注：实际记录已在 EquipmentService 中完成，此观察者仅用于日志记录
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StatusHistoryObserver implements EquipmentStatusObserver {

    private final EquipmentStatusSubject statusSubject;

    @PostConstruct
    public void init() {
        statusSubject.registerObserver(this);
    }

    @Override
    public void onStatusChanged(Equipment equipment, EquipmentStatus oldStatus, EquipmentStatus newStatus) {
        log.info("观察者记录: 设备 {} 状态变更 {} -> {}", equipment.getCode(), oldStatus, newStatus);
    }
}
