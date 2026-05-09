package com.workshop.pattern.factory;

import com.workshop.dto.equipment.EquipmentCreateRequest;
import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.entity.enums.EquipmentType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 包装机工厂
 */
@Component
public class PackagingMachineFactory implements EquipmentFactory {

    /**
     * 创建包装机设备
     */
    @Override
    public Equipment createEquipment(EquipmentCreateRequest request) {
        return Equipment.builder()
                .code(request.getCode())
                .name(request.getName())
                .type(EquipmentType.PACKAGING_MACHINE)
                .status(EquipmentStatus.IDLE)
                .location(request.getLocation())
                .temperature(BigDecimal.ZERO)
                .runningHours(0)
                .todayOutput(0)
                .build();
    }
}
