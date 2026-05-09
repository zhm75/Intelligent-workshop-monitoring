package com.workshop.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 看板数据DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {

    private EquipmentStats equipmentStats;     // 设备统计
    private WorkOrderStats workOrderStats;     // 工单统计
    private ProductionStats productionStats;   // 产量统计
    private List<TrendData> productionTrend;   // 产量趋势

    /**
     * 设备统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EquipmentStats {
        private long total;       // 总数
        private long running;     // 运行中
        private long idle;        // 空闲
        private long fault;       // 故障
        private long maintenance; // 维护中
    }

    /**
     * 工单统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkOrderStats {
        private long total;       // 总数
        private long pending;     // 待派工
        private long dispatched;  // 已派工
        private long inProgress;  // 进行中
        private long completed;   // 已完成
        private long cancelled;   // 已取消
    }

    /**
     * 产量统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductionStats {
        private long todayOutput;          // 今日产量
        private long weekOutput;           // 本周产量
        private long monthOutput;          // 本月产量
        private long todayCompletedOrders; // 今日完成工单
    }

    /**
     * 趋势数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendData {
        private String date;   // 日期
        private long output;   // 产量
        private long orders;   // 工单数
    }
}
