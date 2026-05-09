package com.workshop.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.workshop.entity.enums.WorkOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 工单状态历史实体
 * 记录工单每次状态变更，用于追溯工单流转过程
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("work_order_status_history")
public class WorkOrderStatusHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long workOrderId;           // 工单ID

    private WorkOrderStatus oldStatus;  // 变更前状态

    private WorkOrderStatus newStatus;  // 变更后状态

    private Long operatorId;            // 操作人ID

    private String operatorName;        // 操作人姓名

    private String remark;              // 备注

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime changedAt;    // 变更时间
}
