package com.workshop.pattern.state;

import com.workshop.entity.enums.WorkOrderStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * 工单状态工厂（状态模式）
 * 根据工单状态返回对应的状态处理对象
 */
@Component
public class WorkOrderStateFactory {

    // 状态 -> 状态处理对象 映射
    private final Map<WorkOrderStatus, WorkOrderState> stateMap = new EnumMap<>(WorkOrderStatus.class);

    public WorkOrderStateFactory() {
        stateMap.put(WorkOrderStatus.PENDING, new PendingState());
        stateMap.put(WorkOrderStatus.DISPATCHED, new DispatchedState());
        stateMap.put(WorkOrderStatus.IN_PROGRESS, new InProgressState());
        stateMap.put(WorkOrderStatus.COMPLETED, new CompletedState());
        stateMap.put(WorkOrderStatus.CANCELLED, new CancelledState());
    }

    // 获取状态处理对象
    public WorkOrderState getState(WorkOrderStatus status) {
        return stateMap.get(status);
    }
}
