package com.workshop.pattern.state;

import com.workshop.entity.WorkOrder;

/**
 * 已完成状态
 */
public class CompletedState extends AbstractWorkOrderState {

    @Override
    public String getStateName() {
        return "已完成";
    }

    // 已完成状态不允许任何操作
}
