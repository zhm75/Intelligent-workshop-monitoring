package com.workshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.workshop.dto.report.EfficiencyReportDTO;
import com.workshop.dto.report.ProductionReportDTO;
import com.workshop.entity.DailyOutputHistory;
import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.mapper.DailyOutputHistoryMapper;
import com.workshop.mapper.EquipmentMapper;
import com.workshop.mapper.EquipmentStatusHistoryMapper;
import com.workshop.mapper.WorkOrderMapper;
import com.workshop.pattern.strategy.ReportGenerationStrategy;
import com.workshop.pattern.strategy.ReportStrategyContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报表服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final EquipmentMapper equipmentMapper;
    private final WorkOrderMapper workOrderMapper;
    private final EquipmentStatusHistoryMapper statusHistoryMapper;
    private final DailyOutputHistoryMapper dailyOutputHistoryMapper;
    private final ReportStrategyContext strategyContext;

    /**
     * 获取产量报表数据（基于每日产量历史表）
     */
    public List<ProductionReportDTO> getProductionReport(LocalDate startDate, LocalDate endDate, Long equipmentId) {
        // 从每日产量历史表查询数据
        LambdaQueryWrapper<DailyOutputHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(DailyOutputHistory::getRecordDate, startDate, endDate);
        if (equipmentId != null) {
            wrapper.eq(DailyOutputHistory::getEquipmentId, equipmentId);
        }
        wrapper.orderByAsc(DailyOutputHistory::getRecordDate);
        
        List<DailyOutputHistory> histories = dailyOutputHistoryMapper.selectList(wrapper);
        
        // 按日期和设备分组统计
        Map<String, ProductionReportDTO> resultMap = new LinkedHashMap<>();
        
        for (DailyOutputHistory history : histories) {
            String key = history.getRecordDate() + "_" + history.getEquipmentId();
            
            // 计划产量按实际产量的1.05倍估算（模拟数据）
            int planned = (int) (history.getOutputCount() * 1.05);
            int actual = history.getOutputCount();
            
            ProductionReportDTO dto = ProductionReportDTO.builder()
                    .date(history.getRecordDate())
                    .equipmentCode(history.getEquipmentCode())
                    .equipmentName(history.getEquipmentName())
                    .plannedQuantity(planned)
                    .actualQuantity(actual)
                    .completedOrders(1)
                    .completionRate(planned > 0 ? (double) actual / planned * 100 : 0.0)
                    .build();
            
            resultMap.put(key, dto);
        }
        
        return new ArrayList<>(resultMap.values());
    }

    /**
     * 获取设备效率报表数据
     * 利用率 = 运行状态持续时长 / 总时长（基于状态历史计算）
     * 故障率 = 故障状态持续时长 / 总时长（基于状态历史计算）
     */
    public List<EfficiencyReportDTO> getEfficiencyReport(LocalDate startDate, LocalDate endDate) {
        List<Equipment> equipments = equipmentMapper.selectList(null);
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);
        
        // 计算总时长（分钟）
        long totalMinutes = java.time.Duration.between(startTime, endTime).toMinutes();

        return equipments.stream().map(equipment -> {
            // 统计故障次数
            long faultCount = statusHistoryMapper.countByEquipmentAndNewStatusAndChangedAtBetween(
                    equipment.getId(), EquipmentStatus.FAULT, startTime, endTime);

            // 获取时间段内的状态历史记录
            List<com.workshop.entity.EquipmentStatusHistory> histories = 
                    statusHistoryMapper.findByEquipmentAndChangedAtBetweenOrderByChangedAt(
                            equipment.getId(), startTime, endTime);
            
            // 计算各状态的持续时长
            long runningMinutes = 0;
            long faultMinutes = 0;
            
            if (histories.isEmpty()) {
                // 没有状态变更记录，根据当前状态判断
                if (equipment.getStatus() == EquipmentStatus.RUNNING) {
                    runningMinutes = totalMinutes;
                } else if (equipment.getStatus() == EquipmentStatus.FAULT) {
                    faultMinutes = totalMinutes;
                }
            } else {
                // 获取时间段开始前的最后状态
                com.workshop.entity.EquipmentStatusHistory lastBefore = 
                        statusHistoryMapper.findLastBeforeTime(equipment.getId(), startTime);
                EquipmentStatus currentStatus = lastBefore != null ? lastBefore.getNewStatus() : EquipmentStatus.IDLE;
                LocalDateTime currentTime = startTime;
                
                // 遍历状态历史，累计各状态时长
                for (com.workshop.entity.EquipmentStatusHistory history : histories) {
                    long duration = java.time.Duration.between(currentTime, history.getChangedAt()).toMinutes();
                    if (currentStatus == EquipmentStatus.RUNNING) {
                        runningMinutes += duration;
                    } else if (currentStatus == EquipmentStatus.FAULT) {
                        faultMinutes += duration;
                    }
                    currentStatus = history.getNewStatus();
                    currentTime = history.getChangedAt();
                }
                
                // 计算最后一个状态到结束时间的时长
                long lastDuration = java.time.Duration.between(currentTime, endTime).toMinutes();
                if (currentStatus == EquipmentStatus.RUNNING) {
                    runningMinutes += lastDuration;
                } else if (currentStatus == EquipmentStatus.FAULT) {
                    faultMinutes += lastDuration;
                }
            }
            
            // 计算利用率和故障率（基于时长）
            BigDecimal utilizationRate = totalMinutes > 0 
                    ? BigDecimal.valueOf(runningMinutes).divide(BigDecimal.valueOf(totalMinutes), 4, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            BigDecimal faultRate = totalMinutes > 0 
                    ? BigDecimal.valueOf(faultMinutes).divide(BigDecimal.valueOf(totalMinutes), 4, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            // 设备类型中文转换
            String equipmentTypeCn = convertEquipmentType(equipment.getType().name());

            return EfficiencyReportDTO.builder()
                    .equipmentId(equipment.getId())
                    .equipmentCode(equipment.getCode())
                    .equipmentName(equipment.getName())
                    .equipmentType(equipmentTypeCn)
                    .utilizationRate(utilizationRate)
                    .faultRate(faultRate)
                    .totalRunningHours(equipment.getRunningHours())
                    .totalOutput(equipment.getTodayOutput())
                    .faultCount((int) faultCount)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 设备类型英文转中文
     */
    private String convertEquipmentType(String type) {
        switch (type) {
            case "CNC_MACHINE": return "数控机床";
            case "ASSEMBLY_LINE": return "装配线";
            case "WELDING_ROBOT": return "焊接机器人";
            case "PACKAGING_MACHINE": return "包装机";
            default: return type;
        }
    }

    /**
     * 导出产量报表
     */
    public byte[] exportProductionReport(LocalDate startDate, LocalDate endDate, Long equipmentId, String format) {
        List<ProductionReportDTO> data = getProductionReport(startDate, endDate, equipmentId);
        List<String> headers = Arrays.asList("日期", "设备编号", "设备名称", "计划产量", "实际产量", "完成工单数", "完成率(%)");
        List<Map<String, Object>> rows = data.stream().map(dto -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("日期", dto.getDate().toString());
            row.put("设备编号", dto.getEquipmentCode());
            row.put("设备名称", dto.getEquipmentName());
            row.put("计划产量", dto.getPlannedQuantity());
            row.put("实际产量", dto.getActualQuantity());
            row.put("完成工单数", dto.getCompletedOrders());
            row.put("完成率(%)", String.format("%.2f", dto.getCompletionRate()));
            return row;
        }).collect(Collectors.toList());
        return strategyContext.generateReport(format, "产量报表", headers, rows);
    }

    /**
     * 导出效率报表
     */
    public byte[] exportEfficiencyReport(LocalDate startDate, LocalDate endDate, String format) {
        List<EfficiencyReportDTO> data = getEfficiencyReport(startDate, endDate);
        List<String> headers = Arrays.asList("设备编号", "设备名称", "设备类型", "利用率(%)", "故障率(%)", "运行时长(h)", "总产量", "故障次数");
        List<Map<String, Object>> rows = data.stream().map(dto -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("设备编号", dto.getEquipmentCode());
            row.put("设备名称", dto.getEquipmentName());
            row.put("设备类型", dto.getEquipmentType());
            // 转换为百分比格式显示（小数 * 100）
            row.put("利用率(%)", String.format("%.2f", dto.getUtilizationRate().multiply(BigDecimal.valueOf(100))));
            row.put("故障率(%)", String.format("%.2f", dto.getFaultRate().multiply(BigDecimal.valueOf(100))));
            row.put("运行时长(h)", dto.getTotalRunningHours());
            row.put("总产量", dto.getTotalOutput());
            row.put("故障次数", dto.getFaultCount());
            return row;
        }).collect(Collectors.toList());
        return strategyContext.generateReport(format, "设备效率报表", headers, rows);
    }

    /**
     * 获取报表生成策略
     */
    public ReportGenerationStrategy getStrategy(String format) {
        return strategyContext.getStrategy(format);
    }
}
