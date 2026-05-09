package com.workshop.dto.workorder;

import com.workshop.entity.WorkOrder;
import com.workshop.entity.enums.WorkOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工单DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderDTO {

    private Long id;                        // 工单ID
    private String orderNo;                 // 工单号
    private String productName;             // 产品名称
    private Integer plannedQuantity;        // 计划数量
    private Integer actualQuantity;         // 实际数量
    private WorkOrderStatus status;         // 状态
    private Long equipmentId;               // 设备ID
    private String equipmentName;           // 设备名称
    private Long operatorId;                // 操作员ID
    private String operatorName;            // 操作员名称
    private LocalDateTime plannedStartTime; // 计划开始时间
    private LocalDateTime plannedEndTime;   // 计划结束时间
    private LocalDateTime actualStartTime;  // 实际开始时间
    private LocalDateTime actualEndTime;    // 实际结束时间
    private BigDecimal efficiency;          // 效率
    private String remark;                  // 备注
    private LocalDateTime createdAt;        // 创建时间
    private LocalDateTime updatedAt;        // 更新时间

    /**
     * 从实体转换
     */
    public static WorkOrderDTO fromEntity(WorkOrder workOrder) {
        return WorkOrderDTO.builder()
                .id(workOrder.getId())
                .orderNo(workOrder.getOrderNo())
                .productName(workOrder.getProductName())
                .plannedQuantity(workOrder.getPlannedQuantity())
                .actualQuantity(workOrder.getActualQuantity())
                .status(workOrder.getStatus())
                .equipmentId(workOrder.getEquipmentId())
                .operatorId(workOrder.getOperatorId())
                .plannedStartTime(workOrder.getPlannedStartTime())
                .plannedEndTime(workOrder.getPlannedEndTime())
                .actualStartTime(workOrder.getActualStartTime())
                .actualEndTime(workOrder.getActualEndTime())
                .efficiency(workOrder.getEfficiency())
                .remark(workOrder.getRemark())
                .createdAt(workOrder.getCreatedAt())
                .updatedAt(workOrder.getUpdatedAt())
                .build();
    }
}
