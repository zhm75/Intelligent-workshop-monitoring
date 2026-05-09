package com.workshop.pattern.observer;

import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 工单通知观察者 - 当设备故障时通知相关工单
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkOrderNotificationObserver implements EquipmentStatusObserver {

    private final EquipmentStatusSubject statusSubject;

    @PostConstruct
    public void init() {
        statusSubject.registerObserver(this);
    }

    @Override
    public void onStatusChanged(Equipment equipment, EquipmentStatus oldStatus, EquipmentStatus newStatus) {
        if (newStatus == EquipmentStatus.FAULT) {
            log.warn("设备 {} 发生故障，需要通知相关工单", equipment.getCode());
            // 这里可以添加通知逻辑，如发送消息、更新工单状态等
        }

        if (oldStatus == EquipmentStatus.FAULT && newStatus == EquipmentStatus.IDLE) {
            log.info("设备 {} 故障已修复，恢复正常", equipment.getCode());
        }
    }
}
