package com.workshop.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 设备效率报表DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EfficiencyReportDTO {

    private Long equipmentId;       // 设备ID
    private String equipmentCode;   // 设备编号
    private String equipmentName;   // 设备名称
    private String equipmentType;   // 设备类型
    private BigDecimal utilizationRate;    // 利用率
    private BigDecimal faultRate;          // 故障率
    private Integer totalRunningHours;     // 总运行时长
    private Integer totalOutput;           // 总产量
    private Integer faultCount;            // 故障次数
}
