package com.workshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.workshop.entity.Equipment;
import com.workshop.entity.WorkOrder;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.entity.enums.EquipmentType;
import com.workshop.entity.enums.WorkOrderStatus;
import com.workshop.mapper.DailyEfficiencyHistoryMapper;
import com.workshop.mapper.DailyOutputHistoryMapper;
import com.workshop.mapper.EquipmentMapper;
import com.workshop.mapper.WorkOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 大屏数据服务
 * 提供设备统计、生产统计、工单统计、报警等大屏展示数据
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final EquipmentMapper equipmentMapper;
    private final WorkOrderMapper workOrderMapper;
    private final DailyOutputHistoryMapper dailyOutputHistoryMapper;
    private final DailyEfficiencyHistoryMapper dailyEfficiencyHistoryMapper;

    /**
     * 获取设备统计数据
     * 包含设备总数、各状态数量、温度数据、运行时长等
     */
    public Map<String, Object> getEquipmentStats() {
        List<Equipment> equipmentList = equipmentMapper.selectList(null);
        List<WorkOrder> allWorkOrders = workOrderMapper.selectList(null);
        
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        
        Map<String, Object> stats = new HashMap<>();
        
        // 设备总数统计
        stats.put("total", equipmentList.size());
        
        // 按状态统计
        Map<EquipmentStatus, Long> statusCount = equipmentList.stream()
                .collect(Collectors.groupingBy(Equipment::getStatus, Collectors.counting()));
        
        long runningCount = statusCount.getOrDefault(EquipmentStatus.RUNNING, 0L);
        stats.put("running", runningCount);
        stats.put("idle", statusCount.getOrDefault(EquipmentStatus.IDLE, 0L));
        stats.put("fault", statusCount.getOrDefault(EquipmentStatus.FAULT, 0L));
        stats.put("maintenance", statusCount.getOrDefault(EquipmentStatus.MAINTENANCE, 0L));
        
        // 今日产量：从设备表的 todayOutput 字段汇总
        int todayOutput = equipmentList.stream().mapToInt(Equipment::getTodayOutput).sum();
        stats.put("todayOutput", todayOutput);
        
        // 昨日产量：从每日产量历史表统计
        Integer yesterdayOutput = dailyOutputHistoryMapper.sumOutputByDate(yesterday);
        if (yesterdayOutput == null) yesterdayOutput = 0;
        
        // 今日完成工单数：actualEndTime 在今天的已完成工单数量
        long todayCompletedOrders = allWorkOrders.stream()
                .filter(wo -> wo.getStatus() == WorkOrderStatus.COMPLETED)
                .filter(wo -> wo.getActualEndTime() != null)
                .filter(wo -> wo.getActualEndTime().toLocalDate().equals(today))
                .count();
        stats.put("todayCompletedOrders", todayCompletedOrders);
        
        // 昨日完成工单数：actualEndTime 在昨天的已完成工单数量
        long yesterdayCompletedOrders = allWorkOrders.stream()
                .filter(wo -> wo.getStatus() == WorkOrderStatus.COMPLETED)
                .filter(wo -> wo.getActualEndTime() != null)
                .filter(wo -> wo.getActualEndTime().toLocalDate().equals(yesterday))
                .count();
        
        // 产量变化率 = (今日产量 - 昨日产量) / 昨日产量 * 100%
        int outputChange = 0;
        if (yesterdayOutput > 0) {
            outputChange = (int) Math.round((double)(todayOutput - yesterdayOutput) / yesterdayOutput * 100);
        } else if (todayOutput > 0) {
            // 昨日数据为0，今日有数据：显示 +100%
            outputChange = 100;
        }
        // 昨日和今日都为0：显示 0%（默认值）
        stats.put("outputChange", outputChange);
        
        // 完成工单变化率 = (今日完成数 - 昨日完成数) / 昨日完成数 * 100%
        int orderChange = 0;
        if (yesterdayCompletedOrders > 0) {
            orderChange = (int) Math.round((double)(todayCompletedOrders - yesterdayCompletedOrders) / yesterdayCompletedOrders * 100);
        } else if (todayCompletedOrders > 0) {
            // 昨日数据为0，今日有数据：显示 +100%
            orderChange = 100;
        }
        // 昨日和今日都为0：显示 0%（默认值）
        stats.put("orderChange", orderChange);
        
        // 按设备类型统计
        Map<String, Long> typeCount = equipmentList.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getType().getDescription(),
                        Collectors.counting()
                ));
        stats.put("typeDistribution", typeCount);

        // 设备温度数据
        List<Map<String, Object>> temperatureData = equipmentList.stream()
                .map(equipment -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", equipment.getName());
                    item.put("code", equipment.getCode());
                    item.put("temperature", equipment.getTemperature());
                    item.put("status", equipment.getStatus().name());
                    item.put("type", equipment.getType().getDescription());
                    return item;
                })
                .collect(Collectors.toList());
        
        stats.put("temperatureData", temperatureData);
        
        // 设备运行时长数据（按运行时长降序排列）
        List<Map<String, Object>> runningHoursData = equipmentList.stream()
                .sorted((a, b) -> b.getRunningHours() - a.getRunningHours())
                .map(equipment -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", equipment.getName());
                    item.put("code", equipment.getCode());
                    item.put("runningHours", equipment.getRunningHours());
                    item.put("type", equipment.getType().getDescription());
                    return item;
                })
                .collect(Collectors.toList());
        
        stats.put("runningHoursData", runningHoursData);
        
        // 设备利用率（运行中设备占比）
        double utilizationRate = equipmentList.isEmpty() ? 0 : 
                (double) statusCount.getOrDefault(EquipmentStatus.RUNNING, 0L) / equipmentList.size() * 100;
        stats.put("utilizationRate", Math.round(utilizationRate * 100) / 100.0);
        
        // 平均温度
        double avgTemperature = equipmentList.stream()
                .mapToDouble(e -> e.getTemperature().doubleValue())
                .average()
                .orElse(0.0);
        stats.put("avgTemperature", Math.round(avgTemperature * 100) / 100.0);
        
        return stats;
    }

    /**
     * 获取生产统计数据
     * 包含今日产量、按类型产量、效率趋势等
     */
    public Map<String, Object> getProductionStats() {
        List<Equipment> equipmentList = equipmentMapper.selectList(null);
        List<WorkOrder> workOrders = workOrderMapper.selectList(null);
        
        Map<String, Object> stats = new HashMap<>();
        
        // 今日总产量（来自设备）
        Integer totalOutput = equipmentList.stream()
                .mapToInt(Equipment::getTodayOutput)
                .sum();
        stats.put("totalOutput", totalOutput);
        
        // 按设备类型统计产量
        Map<String, Integer> outputByType = equipmentList.stream()
                .collect(Collectors.groupingBy(
                        equipment -> equipment.getType().getDescription(),
                        Collectors.summingInt(Equipment::getTodayOutput)
                ));
        stats.put("outputByType", outputByType);
        
        // 计划产量与实际产量对比（计划产量基于工单数据）
        List<Map<String, Object>> planVsActual = new ArrayList<>();
        Map<EquipmentType, List<Equipment>> equipmentByType = equipmentList.stream()
                .collect(Collectors.groupingBy(Equipment::getType));
        
        for (Map.Entry<EquipmentType, List<Equipment>> entry : equipmentByType.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("type", entry.getKey().getDescription());
            int actual = entry.getValue().stream().mapToInt(Equipment::getTodayOutput).sum();
            
            // 计划产量：从该类型设备关联的工单中统计计划数量
            List<Long> equipmentIds = entry.getValue().stream().map(Equipment::getId).collect(Collectors.toList());
            int planned = workOrders.stream()
                    .filter(wo -> equipmentIds.contains(wo.getEquipmentId()))
                    .mapToInt(WorkOrder::getPlannedQuantity)
                    .sum();
            
            // 如果没有工单数据，计划产量设为0
            item.put("planned", planned);
            item.put("actual", actual);
            item.put("rate", planned > 0 ? Math.round((double) actual / planned * 100) : 0);
            planVsActual.add(item);
        }
        stats.put("planVsActual", planVsActual);
        
        // 生产效率趋势（基于真实工单数据）
        List<Map<String, Object>> efficiencyTrend = generateEfficiencyTrendFromOrders(workOrders);
        stats.put("efficiencyTrend", efficiencyTrend);
        
        // 近7天产量趋势
        List<Map<String, Object>> outputTrend = generateOutputTrend(workOrders);
        stats.put("outputTrend", outputTrend);
        
        // 平均生产效率
        OptionalDouble avgEfficiency = workOrders.stream()
                .filter(wo -> wo.getEfficiency() != null)
                .mapToDouble(wo -> wo.getEfficiency().doubleValue())
                .average();
        stats.put("avgEfficiency", Math.round(avgEfficiency.orElse(0.0) * 100) / 100.0);
        
        return stats;
    }


    /**
     * 获取工单统计数据
     * 包含工单总数、各状态数量、今日完成数、效率等
     */
    public Map<String, Object> getWorkOrderStats() {
        List<WorkOrder> workOrders = workOrderMapper.selectList(null);
        
        Map<String, Object> stats = new HashMap<>();
        
        // 工单总数
        stats.put("total", workOrders.size());
        
        // 按状态统计
        Map<WorkOrderStatus, Long> statusCount = workOrders.stream()
                .collect(Collectors.groupingBy(WorkOrder::getStatus, Collectors.counting()));
        
        stats.put("completed", statusCount.getOrDefault(WorkOrderStatus.COMPLETED, 0L));
        stats.put("inProgress", statusCount.getOrDefault(WorkOrderStatus.IN_PROGRESS, 0L));
        stats.put("dispatched", statusCount.getOrDefault(WorkOrderStatus.DISPATCHED, 0L));
        stats.put("pending", statusCount.getOrDefault(WorkOrderStatus.PENDING, 0L));
        stats.put("cancelled", statusCount.getOrDefault(WorkOrderStatus.CANCELLED, 0L));
        
        // 今日完成工单数
        LocalDate today = LocalDate.now();
        long todayCompleted = workOrders.stream()
                .filter(wo -> wo.getStatus() == WorkOrderStatus.COMPLETED)
                .filter(wo -> wo.getActualEndTime() != null)
                .filter(wo -> wo.getActualEndTime().toLocalDate().equals(today))
                .count();
        stats.put("todayCompleted", todayCompleted);
        
        // 今日新建工单数
        long todayCreated = workOrders.stream()
                .filter(wo -> wo.getCreatedAt() != null)
                .filter(wo -> wo.getCreatedAt().toLocalDate().equals(today))
                .count();
        stats.put("todayCreated", todayCreated);
        
        // 平均完成效率
        OptionalDouble avgEfficiency = workOrders.stream()
                .filter(wo -> wo.getEfficiency() != null)
                .mapToDouble(wo -> wo.getEfficiency().doubleValue())
                .average();
        stats.put("avgEfficiency", Math.round(avgEfficiency.orElse(0.0) * 100) / 100.0);
        
        // 工单完成率
        long totalNonCancelled = workOrders.stream()
                .filter(wo -> wo.getStatus() != WorkOrderStatus.CANCELLED)
                .count();
        double completionRate = totalNonCancelled > 0 ? 
                (double) statusCount.getOrDefault(WorkOrderStatus.COMPLETED, 0L) / totalNonCancelled * 100 : 0;
        stats.put("completionRate", Math.round(completionRate * 100) / 100.0);
        
        // 近7天工单完成趋势
        List<Map<String, Object>> completionTrend = generateCompletionTrend(workOrders);
        stats.put("completionTrend", completionTrend);
        
        return stats;
    }

    /**
     * 获取实时报警数据
     * 基于设备状态和温度生成报警信息
     */
    public Map<String, Object> getAlerts() {
        List<Equipment> equipmentList = equipmentMapper.selectList(null);
        
        List<Map<String, Object>> alerts = new ArrayList<>();
        
        // 生成基于设备状态的报警
        for (Equipment equipment : equipmentList) {
            // 故障报警
            if (equipment.getStatus() == EquipmentStatus.FAULT) {
                Map<String, Object> alert = new HashMap<>();
                alert.put("id", equipment.getId());
                alert.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                alert.put("message", "设备" + equipment.getCode() + "发生故障");
                alert.put("level", "error");
                alert.put("levelText", "故障");
                alert.put("equipmentCode", equipment.getCode());
                alert.put("equipmentName", equipment.getName());
                alert.put("location", equipment.getLocation());
                alerts.add(alert);
            } 
            // 高温报警（>80°C）
            else if (equipment.getTemperature().compareTo(new BigDecimal("80")) > 0) {
                Map<String, Object> alert = new HashMap<>();
                alert.put("id", equipment.getId() + 1000);
                alert.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                alert.put("message", "设备" + equipment.getCode() + "温度过高(" + equipment.getTemperature() + "°C)");
                alert.put("level", "warning");
                alert.put("levelText", "警告");
                alert.put("equipmentCode", equipment.getCode());
                alert.put("equipmentName", equipment.getName());
                alert.put("location", equipment.getLocation());
                alerts.add(alert);
            }
            // 中温预警（>60°C）
            else if (equipment.getTemperature().compareTo(new BigDecimal("60")) > 0) {
                Map<String, Object> alert = new HashMap<>();
                alert.put("id", equipment.getId() + 2000);
                alert.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                alert.put("message", "设备" + equipment.getCode() + "温度偏高(" + equipment.getTemperature() + "°C)");
                alert.put("level", "info");
                alert.put("levelText", "提示");
                alert.put("equipmentCode", equipment.getCode());
                alert.put("equipmentName", equipment.getName());
                alert.put("location", equipment.getLocation());
                alerts.add(alert);
            }
            // 维护中提醒
            else if (equipment.getStatus() == EquipmentStatus.MAINTENANCE) {
                Map<String, Object> alert = new HashMap<>();
                alert.put("id", equipment.getId() + 3000);
                alert.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                alert.put("message", "设备" + equipment.getCode() + "正在维护中");
                alert.put("level", "info");
                alert.put("levelText", "维护");
                alert.put("equipmentCode", equipment.getCode());
                alert.put("equipmentName", equipment.getName());
                alert.put("location", equipment.getLocation());
                alerts.add(alert);
            }
        }
        
        // 按级别排序：error > warning > info
        alerts.sort((a, b) -> {
            Map<String, Integer> levelOrder = Map.of("error", 0, "warning", 1, "info", 2);
            return levelOrder.getOrDefault(a.get("level"), 3) - levelOrder.getOrDefault(b.get("level"), 3);
        });
        
        Map<String, Object> result = new HashMap<>();
        result.put("alerts", alerts.stream().limit(10).collect(Collectors.toList()));
        result.put("total", alerts.size());
        result.put("errorCount", alerts.stream().filter(a -> "error".equals(a.get("level"))).count());
        result.put("warningCount", alerts.stream().filter(a -> "warning".equals(a.get("level"))).count());
        result.put("infoCount", alerts.stream().filter(a -> "info".equals(a.get("level"))).count());
        
        return result;
    }


    /**
     * 获取综合大屏数据
     * 聚合所有统计数据
     */
    public Map<String, Object> getScreenData() {
        Map<String, Object> screenData = new HashMap<>();
        
        // 基础统计数据
        screenData.put("equipment", getEquipmentStats());
        screenData.put("production", getProductionStats());
        screenData.put("workOrder", getWorkOrderStats());
        screenData.put("alerts", getAlerts());
        
        // 生产计划进度（基于真实工单数据）
        List<WorkOrder> inProgressOrders = workOrderMapper.selectList(
                new LambdaQueryWrapper<WorkOrder>()
                        .eq(WorkOrder::getStatus, WorkOrderStatus.IN_PROGRESS)
                        .orderByDesc(WorkOrder::getCreatedAt)
                        .last("LIMIT 6")
        );
        
        List<Map<String, Object>> productionPlans = inProgressOrders.stream()
                .map(wo -> {
                    Map<String, Object> plan = new HashMap<>();
                    plan.put("id", wo.getId());
                    plan.put("name", wo.getProductName());
                    int progress = wo.getPlannedQuantity() > 0 ? 
                            (int) ((double) wo.getActualQuantity() / wo.getPlannedQuantity() * 100) : 0;
                    plan.put("progress", Math.min(progress, 100));
                    plan.put("planned", wo.getPlannedQuantity());
                    plan.put("actual", wo.getActualQuantity());
                    plan.put("orderNo", wo.getOrderNo());
                    return plan;
                })
                .collect(Collectors.toList());
        
        screenData.put("productionPlans", productionPlans);
        
        // 系统概览数据
        Map<String, Object> overview = new HashMap<>();
        overview.put("updateTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        overview.put("systemStatus", "正常运行");
        screenData.put("overview", overview);
        
        return screenData;
    }

    /**
     * 基于效率历史表生成效率趋势（近7天每天的平均效率）
     * 当天数据从运行中工单实时计算
     */
    private List<Map<String, Object>> generateEfficiencyTrendFromOrders(List<WorkOrder> workOrders) {
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        // 生成近7天的效率数据
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Map<String, Object> point = new HashMap<>();
            point.put("time", date.format(java.time.format.DateTimeFormatter.ofPattern("MM/dd")));
            
            double efficiency = 0.0;
            
            if (i == 0) {
                // 今天：从运行中工单实时计算效率
                double inProgressEfficiency = workOrders.stream()
                        .filter(wo -> wo.getStatus() == WorkOrderStatus.IN_PROGRESS)
                        .filter(wo -> wo.getPlannedQuantity() != null && wo.getPlannedQuantity() > 0)
                        .mapToDouble(wo -> {
                            int actual = wo.getActualQuantity() != null ? wo.getActualQuantity() : 0;
                            return (double) actual / wo.getPlannedQuantity() * 100;
                        })
                        .average()
                        .orElse(0.0);
                
                // 今天完成的工单效率
                double completedEfficiency = workOrders.stream()
                        .filter(wo -> wo.getActualEndTime() != null)
                        .filter(wo -> wo.getActualEndTime().toLocalDate().equals(today))
                        .filter(wo -> wo.getEfficiency() != null)
                        .mapToDouble(wo -> wo.getEfficiency().doubleValue())
                        .average()
                        .orElse(0.0);
                
                if (completedEfficiency > 0 && inProgressEfficiency > 0) {
                    efficiency = (completedEfficiency + inProgressEfficiency) / 2;
                } else {
                    efficiency = Math.max(completedEfficiency, inProgressEfficiency);
                }
            } else {
                // 历史日期：从效率历史表查询
                BigDecimal historyEfficiency = dailyEfficiencyHistoryMapper.getEfficiencyByDate(date);
                efficiency = historyEfficiency != null ? historyEfficiency.doubleValue() : 0.0;
            }
            
            point.put("efficiency", Math.round(efficiency));
            trend.add(point);
        }
        
        return trend;
    }

    /**
     * 生成近7天产量趋势（基于每日产量历史表）
     */
    private List<Map<String, Object>> generateOutputTrend(List<WorkOrder> workOrders) {
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Map<String, Object> point = new HashMap<>();
            point.put("date", date.format(DateTimeFormatter.ofPattern("MM/dd")));
            
            int output;
            if (i == 0) {
                // 今天：从设备表的 todayOutput 汇总
                List<Equipment> equipmentList = equipmentMapper.selectList(null);
                output = equipmentList.stream().mapToInt(Equipment::getTodayOutput).sum();
            } else {
                // 历史日期：从每日产量历史表查询
                Integer historyOutput = dailyOutputHistoryMapper.sumOutputByDate(date);
                output = historyOutput != null ? historyOutput : 0;
            }
            
            point.put("output", output);
            trend.add(point);
        }
        
        return trend;
    }

    /**
     * 生成近7天工单完成趋势（基于真实工单数据）
     */
    private List<Map<String, Object>> generateCompletionTrend(List<WorkOrder> workOrders) {
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Map<String, Object> point = new HashMap<>();
            point.put("date", date.format(DateTimeFormatter.ofPattern("MM/dd")));
            
            // 统计该日期完成的工单数
            long completed = workOrders.stream()
                    .filter(wo -> wo.getStatus() == WorkOrderStatus.COMPLETED)
                    .filter(wo -> wo.getActualEndTime() != null)
                    .filter(wo -> wo.getActualEndTime().toLocalDate().equals(date))
                    .count();
            
            point.put("completed", completed);
            trend.add(point);
        }
        
        return trend;
    }
}
