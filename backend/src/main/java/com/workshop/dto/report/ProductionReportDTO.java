package com.workshop.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 产量报表DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductionReportDTO {

    private LocalDate date;          // 日期
    private String equipmentCode;    // 设备编号
    private String equipmentName;    // 设备名称
    private Integer plannedQuantity; // 计划产量
    private Integer actualQuantity;  // 实际产量
    private Integer completedOrders; // 完成工单数
    private Double completionRate;   // 完成率
}
