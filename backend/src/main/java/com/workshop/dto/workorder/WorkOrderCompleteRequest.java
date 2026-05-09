package com.workshop.dto.workorder;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 工单完成请求
 */
@Data
public class WorkOrderCompleteRequest {

    @NotNull(message = "实际产量不能为空")
    @Min(value = 0, message = "实际产量不能为负数")
    private Integer actualQuantity;
}
