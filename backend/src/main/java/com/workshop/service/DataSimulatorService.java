package com.workshop.service;

import com.workshop.entity.DailyEfficiencyHistory;
import com.workshop.entity.DailyOutputHistory;
import com.workshop.entity.Equipment;
import com.workshop.entity.EquipmentStatusHistory;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.mapper.DailyEfficiencyHistoryMapper;
import com.workshop.mapper.DailyOutputHistoryMapper;
import com.workshop.mapper.EquipmentMapper;
import com.workshop.mapper.EquipmentStatusHistoryMapper;
import com.workshop.pattern.observer.EquipmentStatusSubject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

/**
 * 设备数据模拟服务
 * 定时模拟设备运行数据（温度、产量、运行时长）和状态变化
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataSimulatorService {

    private final EquipmentMapper equipmentMapper;
    private final EquipmentStatusHistoryMapper statusHistoryMapper;
    private final DailyOutputHistoryMapper dailyOutputHistoryMapper;
    private final DailyEfficiencyHistoryMapper dailyEfficiencyHistoryMapper;
    private final EquipmentStatusSubject statusSubject;
    private final Random random = new Random();

    // 温度范围
    private static final double MIN_TEMP = 20.0;
    private static final double MAX_TEMP = 85.0;
    private static final double FAULT_TEMP_THRESHOLD = 80.0;  // 高温故障阈值
    
    // 状态变化概率
    private static final double FAULT_PROBABILITY = 0.02;     // 故障概率2%
    private static final double RECOVERY_PROBABILITY = 0.3;   // 故障恢复概率30%

    /**
     * 每5秒模拟一次设备数据
     */
    @Scheduled(fixedRate = 5000)
    @Transactional
    public void simulateEquipmentData() {
        List<Equipment> equipments = equipmentMapper.selectList(null);
        if (equipments.isEmpty()) return;

        for (Equipment equipment : equipments) {
            simulateEquipment(equipment);
            equipmentMapper.updateById(equipment);
        }
        log.debug("模拟数据更新完成，共更新 {} 台设备", equipments.size());
    }

    /**
     * 每天凌晨0点重置所有设备的今日产量
     * 重置前先保存当天的产量和效率到历史表
     */
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void resetDailyOutput() {
        List<Equipment> equipments = equipmentMapper.selectList(null);
        LocalDate yesterday = LocalDate.now().minusDays(1);
        
        int totalOutput = 0;
        for (Equipment equipment : equipments) {
            // 保存昨日产量到历史表
            if (equipment.getTodayOutput() != null && equipment.getTodayOutput() > 0) {
                DailyOutputHistory history = DailyOutputHistory.builder()
                        .equipmentId(equipment.getId())
                        .equipmentCode(equipment.getCode())
                        .equipmentName(equipment.getName())
                        .recordDate(yesterday)
                        .outputCount(equipment.getTodayOutput())
                        .build();
                dailyOutputHistoryMapper.insert(history);
                totalOutput += equipment.getTodayOutput();
            }
            
            // 重置今日产量
            equipment.setTodayOutput(0);
            equipmentMapper.updateById(equipment);
        }
        
        // 保存昨日效率到历史表（模拟效率在85%-100%之间）
        BigDecimal avgEfficiency = BigDecimal.valueOf(85 + random.nextDouble() * 15)
                .setScale(2, RoundingMode.HALF_UP);
        DailyEfficiencyHistory efficiencyHistory = DailyEfficiencyHistory.builder()
                .recordDate(yesterday)
                .avgEfficiency(avgEfficiency)
                .completedOrders(5 + random.nextInt(10))
                .totalOutput(totalOutput)
                .build();
        dailyEfficiencyHistoryMapper.insert(efficiencyHistory);
        
        log.info("已保存昨日数据并重置今日产量，共 {} 台设备，总产量 {}", equipments.size(), totalOutput);
    }

    // 模拟单台设备
    private void simulateEquipment(Equipment equipment) {
        // 维护中的设备不模拟
        if (equipment.getStatus() == EquipmentStatus.MAINTENANCE) return;

        updateTemperature(equipment);
        if (equipment.getStatus() == EquipmentStatus.RUNNING) {
            updateRunningData(equipment);
        }
        simulateStatusChange(equipment);
    }

    // 模拟温度变化
    private void updateTemperature(Equipment equipment) {
        BigDecimal currentTemp = equipment.getTemperature();
        if (currentTemp == null) currentTemp = BigDecimal.valueOf(25.0);

        double temp = currentTemp.doubleValue();
        double change = (random.nextDouble() - 0.5) * 5;  // -2.5 ~ +2.5
        
        // 运行中温度上升，空闲温度下降
        if (equipment.getStatus() == EquipmentStatus.RUNNING) change += 0.5;
        else change -= 0.3;

        temp = Math.max(MIN_TEMP, Math.min(MAX_TEMP, temp + change));
        equipment.setTemperature(BigDecimal.valueOf(temp).setScale(2, RoundingMode.HALF_UP));
    }

    // 模拟运行数据（运行时长、产量）
    private void updateRunningData(Equipment equipment) {
        Integer runningHours = equipment.getRunningHours();
        if (runningHours == null) runningHours = 0;
        equipment.setRunningHours(runningHours + random.nextInt(2));

        Integer todayOutput = equipment.getTodayOutput();
        if (todayOutput == null) todayOutput = 0;
        equipment.setTodayOutput(todayOutput + random.nextInt(4));
    }

    // 模拟状态变化
    private void simulateStatusChange(Equipment equipment) {
        EquipmentStatus currentStatus = equipment.getStatus();
        EquipmentStatus newStatus = currentStatus;
        String reason = null;

        switch (currentStatus) {
            case RUNNING:
                // 高温可能导致故障
                if (equipment.getTemperature() != null && equipment.getTemperature().doubleValue() > FAULT_TEMP_THRESHOLD) {
                    if (random.nextDouble() < 0.3) {
                        newStatus = EquipmentStatus.FAULT;
                        reason = "温度过高导致故障";
                    }
                } else if (random.nextDouble() < FAULT_PROBABILITY) {
                    newStatus = EquipmentStatus.FAULT;
                    reason = "随机故障";
                }
                break;
            case IDLE:
                // 空闲设备可能开始运行
                if (random.nextDouble() < 0.2) {
                    newStatus = EquipmentStatus.RUNNING;
                    reason = "开始新任务";
                }
                break;
            case FAULT:
                // 故障设备可能恢复
                if (random.nextDouble() < RECOVERY_PROBABILITY) {
                    newStatus = EquipmentStatus.IDLE;
                    reason = "故障修复";
                }
                break;
            default:
                break;
        }

        // 状态变化时记录历史
        if (newStatus != currentStatus) {
            recordStatusChange(equipment, currentStatus, newStatus, reason);
            equipment.setStatus(newStatus);
        }
    }

    // 记录状态变更
    private void recordStatusChange(Equipment equipment, EquipmentStatus oldStatus, EquipmentStatus newStatus, String reason) {
        EquipmentStatusHistory history = EquipmentStatusHistory.builder()
                .equipmentId(equipment.getId())
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .reason(reason)
                .build();
        statusHistoryMapper.insert(history);
        statusSubject.notifyObservers(equipment, oldStatus, newStatus);
        log.info("设备 {} 状态变更: {} -> {}", equipment.getCode(), oldStatus, newStatus);
    }
}
