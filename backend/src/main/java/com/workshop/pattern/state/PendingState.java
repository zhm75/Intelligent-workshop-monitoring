package com.workshop.pattern.state;

import com.workshop.entity.WorkOrder;
import com.workshop.entity.enums.WorkOrderStatus;

/**
 * 待处理状态
 */
public class PendingState extends AbstractWorkOrderState {

    @Override
    public String getStateName() {
        return "待处理";
    }

    /**
     * 派发工单
     */
    @Override
    public void dispatch(WorkOrder workOrder, Long equipmentId, Long operatorId) {
        workOrder.setEquipmentId(equipmentId);
        workOrder.setOperatorId(operatorId);
        workOrder.setStatus(WorkOrderStatus.DISPATCHED);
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
