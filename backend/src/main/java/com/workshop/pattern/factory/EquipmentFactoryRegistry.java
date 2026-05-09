package com.workshop.pattern.factory;

import com.workshop.dto.equipment.EquipmentCreateRequest;
import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentType;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * 设备工厂注册器（工厂方法模式）
 * 管理所有设备工厂，根据设备类型选择对应工厂创建设备
 */
@Component
@RequiredArgsConstructor
public class EquipmentFactoryRegistry {

    private final CNCMachineFactory cncMachineFactory;
    private final AssemblyLineFactory assemblyLineFactory;
    private final WeldingRobotFactory weldingRobotFactory;
    private final PackagingMachineFactory packagingMachineFactory;

    // 设备类型 -> 工厂 映射
    private final Map<EquipmentType, EquipmentFactory> factories = new EnumMap<>(EquipmentType.class);

    // 初始化时注册所有工厂
    @PostConstruct
    public void init() {
        factories.put(EquipmentType.CNC_MACHINE, cncMachineFactory);
        factories.put(EquipmentType.ASSEMBLY_LINE, assemblyLineFactory);
        factories.put(EquipmentType.WELDING_ROBOT, weldingRobotFactory);
        factories.put(EquipmentType.PACKAGING_MACHINE, packagingMachineFactory);
    }

    /**
     * 根据类型创建设备
     */
    public Equipment createEquipment(EquipmentType type, EquipmentCreateRequest request) {
        EquipmentFactory factory = factories.get(type);
        if (factory == null) {
            throw new IllegalArgumentException("不支持的设备类型: " + type);
        }
        return factory.createEquipment(request);
    }

    // 获取指定类型的工厂
    public EquipmentFactory getFactory(EquipmentType type) {
        return factories.get(type);
    }
}
