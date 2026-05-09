package com.workshop.entity.enums;

import lombok.Getter;

/**
 * 工单状态枚举
 * 工单生命周期：PENDING -> DISPATCHED -> IN_PROGRESS -> COMPLETED/CANCELLED
 */
@Getter
public enum WorkOrderStatus {
    PENDING("待派发"),
    DISPATCHED("已派发"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private final String description;

    WorkOrderStatus(String description) {
        this.description = description;
    }
}
