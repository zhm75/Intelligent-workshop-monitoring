package com.workshop.pattern.state;

import com.workshop.entity.WorkOrder;
import com.workshop.entity.enums.WorkOrderStatus;

import java.time.LocalDateTime;

/**
 * 已派发状态
 */
public class DispatchedState extends AbstractWorkOrderState {

    @Override
    public String getStateName() {
        return "已派发";
    }

    /**
     * 开始工单
     */
    @Override
    public void start(WorkOrder workOrder) {
        workOrder.setStatus(WorkOrderStatus.IN_PROGRESS);
        workOrder.setActualStartTime(LocalDateTime.now());
    }

    /**
     * 取消工单
     */
    @Override
    public void cancel(WorkOrder workOrder, String reason) {
        workOrder.setStatus(WorkOrderStatus.CANCELLED);
        workOrder.setRemark(reason);
    }
}
