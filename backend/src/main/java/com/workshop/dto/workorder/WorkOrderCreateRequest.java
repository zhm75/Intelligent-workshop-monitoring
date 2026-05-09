package com.workshop.dto.workorder;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单创建请求
 */
@Data
public class WorkOrderCreateRequest {

    @NotBlank(message = "产品名称不能为空")
    @Size(max = 100, message = "产品名称长度不能超过100")
    private String productName;

    @NotNull(message = "计划数量不能为空")
    @Min(value = 1, message = "计划数量必须大于0")
    private Integer plannedQuantity;

    private LocalDateTime plannedStartTime;

    private LocalDateTime plannedEndTime;

    private String remark;
}
