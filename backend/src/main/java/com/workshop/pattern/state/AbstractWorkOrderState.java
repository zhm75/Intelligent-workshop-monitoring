package com.workshop.pattern.state;

import com.workshop.entity.WorkOrder;
import com.workshop.exception.BusinessException;

/**
 * 工单状态抽象基类 - 默认实现抛出异常
 */
public abstract class AbstractWorkOrderState implements WorkOrderState {

    /**
     * 派发操作 - 默认不允许
     */
    @Override
    public void dispatch(WorkOrder workOrder, Long equipmentId, Long operatorId) {
        throw new BusinessException("当前状态[" + getStateName() + "]不允许派发操作");
    }

    /**
     * 开始操作 - 默认不允许
     */
    @Override
    public void start(WorkOrder workOrder) {
        throw new BusinessException("当前状态[" + getStateName() + "]不允许开始操作");
    }

    /**
     * 完成操作 - 默认不允许
     */
    @Override
    public void complete(WorkOrder workOrder, Integer actualQuantity) {
        throw new BusinessException("当前状态[" + getStateName() + "]不允许完成操作");
    }

    /**
     * 取消操作 - 默认不允许
     */
    @Override
    public void cancel(WorkOrder workOrder, String reason) {
        throw new BusinessException("当前状态[" + getStateName() + "]不允许取消操作");
    }
}
