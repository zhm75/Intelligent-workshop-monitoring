package com.workshop.pattern.state;

import com.workshop.entity.WorkOrder;

/**
 * 已取消状态
 */
public class CancelledState extends AbstractWorkOrderState {

    @Override
    public String getStateName() {
        return "已取消";
    }

    // 已取消状态不允许任何操作
}
