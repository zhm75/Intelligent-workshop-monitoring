package com.workshop.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.workshop.entity.enums.WorkOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工单实体
 * 存储生产工单信息，支持全生命周期管理
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("work_order")
public class WorkOrder {

    @TableId(type = IdType.AUTO)
    private Long id;                        // 工单ID

    private String orderNo;                 // 工单编号（自动生成）

    private String productName;             // 产品名称

    private Integer plannedQuantity;        // 计划产量

    private Integer actualQuantity;         // 实际产量

    private WorkOrderStatus status;         // 工单状态

    private Long equipmentId;               // 分配的设备ID

    private Long operatorId;                // 操作员ID

    private Long creatorId;                 // 创建人ID

    private LocalDateTime plannedStartTime; // 计划开始时间

    private LocalDateTime plannedEndTime;   // 计划结束时间

    private LocalDateTime actualStartTime;  // 实际开始时间

    private LocalDateTime actualEndTime;    // 实际结束时间

    private BigDecimal efficiency;          // 完成效率（实际/计划*100）

    private String remark;                  // 备注

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
