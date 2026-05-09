package com.workshop.controller;

import com.workshop.common.ApiResponse;
import com.workshop.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 大屏数据控制器
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 获取设备统计数据
     */
    @GetMapping("/equipment-stats")
    public ApiResponse<Map<String, Object>> getEquipmentStats() {
        return ApiResponse.success(dashboardService.getEquipmentStats());
    }

    /**
     * 获取生产统计数据
     */
    @GetMapping("/production-stats")
    public ApiResponse<Map<String, Object>> getProductionStats() {
        return ApiResponse.success(dashboardService.getProductionStats());
    }

    /**
     * 获取工单统计数据
     */
    @GetMapping("/work-order-stats")
    public ApiResponse<Map<String, Object>> getWorkOrderStats() {
        return ApiResponse.success(dashboardService.getWorkOrderStats());
    }

    /**
     * 获取实时报警数据
     */
    @GetMapping("/alerts")
    public ApiResponse<Map<String, Object>> getAlerts() {
        return ApiResponse.success(dashboardService.getAlerts());
    }

    /**
     * 获取综合大屏数据
     */
    @GetMapping("/screen-data")
    public ApiResponse<Map<String, Object>> getScreenData() {
        return ApiResponse.success(dashboardService.getScreenData());
    }
}