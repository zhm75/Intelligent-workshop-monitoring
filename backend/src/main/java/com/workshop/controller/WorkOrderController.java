package com.workshop.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.workshop.common.ApiResponse;
import com.workshop.common.PageResult;
import com.workshop.dto.workorder.*;
import com.workshop.entity.WorkOrderStatusHistory;
import com.workshop.entity.enums.WorkOrderStatus;
import com.workshop.service.WorkOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 工单管理控制器
 * 权限说明：
 * - 查看：所有已登录用户
 * - 创建/派发/取消：ADMIN、MANAGER
 * - 开始/完成：所有已登录用户
 */
@RestController
@RequestMapping("/api/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    /**
     * 分页查询工单（所有已登录用户可访问）
     */
    @GetMapping
    public ApiResponse<PageResult<WorkOrderDTO>> getWorkOrders(
            @RequestParam(required = false) WorkOrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(workOrderService.getWorkOrders(status, page, size));
    }

    /**
     * 获取工单详情（所有已登录用户可访问）
     */
    @GetMapping("/{id}")
    public ApiResponse<WorkOrderDTO> getWorkOrderById(@PathVariable Long id) {
        return ApiResponse.success(workOrderService.getWorkOrderById(id));
    }

    /**
     * 创建工单（仅ADMIN、MANAGER可操作）
     */
    @PostMapping
    @SaCheckRole(value = {"ADMIN", "MANAGER"}, mode = SaMode.OR)
    public ApiResponse<WorkOrderDTO> createWorkOrder(@Valid @RequestBody WorkOrderCreateRequest request) {
        return ApiResponse.success("工单创建成功", workOrderService.createWorkOrder(request));
    }

    /**
     * 派发工单（仅ADMIN、MANAGER可操作）
     */
    @PostMapping("/{id}/dispatch")
    @SaCheckRole(value = {"ADMIN", "MANAGER"}, mode = SaMode.OR)
    public ApiResponse<WorkOrderDTO> dispatchWorkOrder(
            @PathVariable Long id,
            @Valid @RequestBody WorkOrderDispatchRequest request) {
        return ApiResponse.success("工单派发成功", workOrderService.dispatchWorkOrder(id, request));
    }

    /**
     * 开始工单（所有已登录用户可操作）
     */
    @PostMapping("/{id}/start")
    public ApiResponse<WorkOrderDTO> startWorkOrder(@PathVariable Long id) {
        return ApiResponse.success("工单已开始", workOrderService.startWorkOrder(id));
    }

    /**
     * 完成工单（所有已登录用户可操作）
     */
    @PostMapping("/{id}/complete")
    public ApiResponse<WorkOrderDTO> completeWorkOrder(
            @PathVariable Long id,
            @Valid @RequestBody WorkOrderCompleteRequest request) {
        return ApiResponse.success("工单已完成", workOrderService.completeWorkOrder(id, request));
    }

    /**
     * 取消工单（仅ADMIN、MANAGER可操作）
     */
    @PostMapping("/{id}/cancel")
    @SaCheckRole(value = {"ADMIN", "MANAGER"}, mode = SaMode.OR)
    public ApiResponse<WorkOrderDTO> cancelWorkOrder(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "用户取消") String reason) {
        return ApiResponse.success("工单已取消", workOrderService.cancelWorkOrder(id, reason));
    }

    /**
     * 获取工单状态历史（所有已登录用户可访问）
     */
    @GetMapping("/{id}/status-history")
    public ApiResponse<List<WorkOrderStatusHistory>> getStatusHistory(@PathVariable Long id) {
        return ApiResponse.success(workOrderService.getStatusHistory(id));
    }
}
