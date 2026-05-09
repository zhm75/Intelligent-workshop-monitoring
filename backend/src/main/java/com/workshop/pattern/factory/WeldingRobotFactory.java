package com.workshop.pattern.factory;

import com.workshop.dto.equipment.EquipmentCreateRequest;
import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.entity.enums.EquipmentType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 焊接机器人工厂
 */
@Component
public class WeldingRobotFactory implements EquipmentFactory {

    /**
     * 创建焊接机器人设备
     */
    @Override
    public Equipment createEquipment(EquipmentCreateRequest request) {
        return Equipment.builder()
                .code(request.getCode())
                .name(request.getName())
                .type(EquipmentType.WELDING_ROBOT)
                .status(EquipmentStatus.IDLE)
                .location(request.getLocation())
                .temperature(BigDecimal.ZERO)
                .runningHours(0)
                .todayOutput(0)
                .build();
    }
}
