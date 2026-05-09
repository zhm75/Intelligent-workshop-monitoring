package com.workshop.dto.workorder;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 工单派发请求
 */
@Data
public class WorkOrderDispatchRequest {

    @NotNull(message = "设备ID不能为空")
    private Long equipmentId;

    @NotNull(message = "操作员ID不能为空")
    private Long operatorId;
}
