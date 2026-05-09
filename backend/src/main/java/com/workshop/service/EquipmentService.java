package com.workshop.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.workshop.dto.equipment.EquipmentCreateRequest;
import com.workshop.dto.equipment.EquipmentDTO;
import com.workshop.dto.equipment.EquipmentStatusChangeRequest;
import com.workshop.dto.equipment.EquipmentUpdateRequest;
import com.workshop.entity.Equipment;
import com.workshop.entity.EquipmentStatusHistory;
import com.workshop.entity.User;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.exception.BusinessException;
import com.workshop.exception.ResourceNotFoundException;
import com.workshop.mapper.EquipmentMapper;
import com.workshop.mapper.EquipmentStatusHistoryMapper;
import com.workshop.mapper.UserMapper;
import com.workshop.pattern.factory.EquipmentFactoryRegistry;
import com.workshop.pattern.observer.EquipmentStatusSubject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 设备服务
 * 处理设备CRUD、状态变更，使用工厂模式创建设备，观察者模式通知状态变更
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentMapper equipmentMapper;
    private final EquipmentStatusHistoryMapper statusHistoryMapper;
    private final UserMapper userMapper;
    private final EquipmentFactoryRegistry factoryRegistry;  // 工厂模式
    private final EquipmentStatusSubject statusSubject;      // 观察者模式

    // 获取所有设备
    public List<EquipmentDTO> getAllEquipments() {
        return equipmentMapper.selectList(null).stream()
                .map(EquipmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // 按状态筛选设备
    public List<EquipmentDTO> getEquipmentsByStatus(EquipmentStatus status) {
        return equipmentMapper.selectList(
                new LambdaQueryWrapper<Equipment>().eq(Equipment::getStatus, status)
        ).stream().map(EquipmentDTO::fromEntity).collect(Collectors.toList());
    }

    // 根据ID获取设备
    public EquipmentDTO getEquipmentById(Long id) {
        Equipment equipment = equipmentMapper.selectById(id);
        if (equipment == null) {
            throw new ResourceNotFoundException("设备不存在: " + id);
        }
        return EquipmentDTO.fromEntity(equipment);
    }

    // 根据编号获取设备
    public EquipmentDTO getEquipmentByCode(String code) {
        Equipment equipment = equipmentMapper.selectOne(
                new LambdaQueryWrapper<Equipment>().eq(Equipment::getCode, code));
        if (equipment == null) {
            throw new ResourceNotFoundException("设备不存在: " + code);
        }
        return EquipmentDTO.fromEntity(equipment);
    }

    /**
     * 创建设备
     * 使用工厂模式根据设备类型创建
     */
    @Transactional
    public EquipmentDTO createEquipment(EquipmentCreateRequest request) {
        // 检查编号唯一性
        Long count = equipmentMapper.selectCount(
                new LambdaQueryWrapper<Equipment>().eq(Equipment::getCode, request.getCode()));
        if (count > 0) {
            throw new BusinessException("设备编号已存在: " + request.getCode());
        }

        // 使用工厂创建设备
        Equipment equipment = factoryRegistry.createEquipment(request.getType(), request);
        equipmentMapper.insert(equipment);
        log.info("创建设备成功: {}", equipment.getCode());
        return EquipmentDTO.fromEntity(equipment);
    }

    // 更新设备信息
    @Transactional
    public EquipmentDTO updateEquipment(Long id, EquipmentUpdateRequest request) {
        Equipment equipment = equipmentMapper.selectById(id);
        if (equipment == null) {
            throw new ResourceNotFoundException("设备不存在: " + id);
        }

        if (request.getName() != null) equipment.setName(request.getName());
        if (request.getLocation() != null) equipment.setLocation(request.getLocation());
        if (request.getStatus() != null && request.getStatus() != equipment.getStatus()) {
            changeStatus(equipment, request.getStatus(), "设备信息更新");
        }

        equipmentMapper.updateById(equipment);
        log.info("更新设备成功: {}", equipment.getCode());
        return EquipmentDTO.fromEntity(equipment);
    }

    /**
     * 变更设备状态
     * 记录历史并通知观察者
     */
    @Transactional
    public EquipmentDTO changeEquipmentStatus(Long id, EquipmentStatusChangeRequest request) {
        Equipment equipment = equipmentMapper.selectById(id);
        if (equipment == null) {
            throw new ResourceNotFoundException("设备不存在: " + id);
        }

        if (equipment.getStatus() == request.getStatus()) {
            throw new BusinessException("设备状态未发生变化");
        }

        changeStatus(equipment, request.getStatus(), request.getReason());
        equipmentMapper.updateById(equipment);
        return EquipmentDTO.fromEntity(equipment);
    }

    // 内部方法：变更状态并记录历史
    private void changeStatus(Equipment equipment, EquipmentStatus newStatus, String reason) {
        EquipmentStatus oldStatus = equipment.getStatus();
        equipment.setStatus(newStatus);

        // 获取当前登录用户信息
        Long operatorId = null;
        String operatorName = "系统";
        try {
            if (StpUtil.isLogin()) {
                operatorId = StpUtil.getLoginIdAsLong();
                User user = userMapper.selectById(operatorId);
                if (user != null) {
                    operatorName = user.getRealName();
                }
            }
        } catch (Exception e) {
            log.warn("获取当前用户信息失败", e);
        }

        // 记录状态历史（包含操作人信息）
        EquipmentStatusHistory history = EquipmentStatusHistory.builder()
                .equipmentId(equipment.getId())
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .reason(reason)
                .operatorId(operatorId)
                .operatorName(operatorName)
                .build();
        statusHistoryMapper.insert(history);
        
        // 通知观察者
        statusSubject.notifyObservers(equipment, oldStatus, newStatus);
    }

    // 删除设备
    @Transactional
    public void deleteEquipment(Long id) {
        Equipment equipment = equipmentMapper.selectById(id);
        if (equipment == null) {
            throw new ResourceNotFoundException("设备不存在: " + id);
        }
        equipmentMapper.deleteById(id);
        log.info("删除设备成功: {}", equipment.getCode());
    }

    // 获取设备状态历史
    public List<EquipmentStatusHistory> getStatusHistory(Long equipmentId) {
        return statusHistoryMapper.selectList(
                new LambdaQueryWrapper<EquipmentStatusHistory>()
                        .eq(EquipmentStatusHistory::getEquipmentId, equipmentId)
                        .orderByDesc(EquipmentStatusHistory::getChangedAt));
    }

    // 统计指定状态的设备数量
    public long countByStatus(EquipmentStatus status) {
        return equipmentMapper.countByStatus(status);
    }

    // 获取今日总产量
    public Long getTodayTotalOutput() {
        Long total = equipmentMapper.sumTodayOutput();
        return total != null ? total : 0L;
    }
}
