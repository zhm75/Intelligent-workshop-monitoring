package com.workshop.pattern.state;

import com.workshop.entity.WorkOrder;
import com.workshop.entity.enums.WorkOrderStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * 进行中状态
 * 可执行：完成、取消
 */
public class InProgressState extends AbstractWorkOrderState {

    @Override
    public String getStateName() {
        return "进行中";
    }

    @Override
    public void complete(WorkOrder workOrder, Integer actualQuantity) {
        workOrder.setStatus(WorkOrderStatus.COMPLETED);
        workOrder.setActualQuantity(actualQuantity);
        workOrder.setActualEndTime(LocalDateTime.now());

        // 计算效率 = 实际产量 / 计划产量 * 100
        if (workOrder.getPlannedQuantity() != null && workOrder.getPlannedQuantity() > 0) {
            BigDecimal efficiency = BigDecimal.valueOf(actualQuantity)
                    .divide(BigDecimal.valueOf(workOrder.getPlannedQuantity()), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            workOrder.setEfficiency(efficiency);
        }
    }

    @Override
    public void cancel(WorkOrder workOrder, String reason) {
        workOrder.setStatus(WorkOrderStatus.CANCELLED);
        workOrder.setRemark(reason);
        workOrder.setActualEndTime(LocalDateTime.now());
    }
}
