package com.workshop.pattern.factory;

import com.workshop.dto.equipment.EquipmentCreateRequest;
import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.entity.enums.EquipmentType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 数控机床工厂
 * 创建CNC_MACHINE类型的设备
 */
@Component
public class CNCMachineFactory implements EquipmentFactory {

    @Override
    public Equipment createEquipment(EquipmentCreateRequest request) {
        return Equipment.builder()
                .code(request.getCode())
                .name(request.getName())
                .type(EquipmentType.CNC_MACHINE)
                .status(EquipmentStatus.IDLE)  // 新设备默认空闲
                .location(request.getLocation())
                .temperature(BigDecimal.ZERO)
                .runningHours(0)
                .todayOutput(0)
                .build();
    }
}
