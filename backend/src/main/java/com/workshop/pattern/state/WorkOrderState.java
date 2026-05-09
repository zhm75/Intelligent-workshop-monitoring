package com.workshop.pattern.state;

import com.workshop.entity.WorkOrder;

/**
 * 工单状态接口（状态模式）
 * 定义工单在不同状态下可执行的操作
 */
public interface WorkOrderState {

    // 获取状态名称
    String getStateName();

    // 派发工单
    void dispatch(WorkOrder workOrder, Long equipmentId, Long operatorId);

    // 开始工单
    void start(WorkOrder workOrder);

    // 完成工单
    void complete(WorkOrder workOrder, Integer actualQuantity);

    // 取消工单
    void cancel(WorkOrder workOrder, String reason);
}
