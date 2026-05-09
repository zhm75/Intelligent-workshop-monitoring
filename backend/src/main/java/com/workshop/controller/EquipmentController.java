package com.workshop.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.workshop.common.ApiResponse;
import com.workshop.dto.equipment.EquipmentCreateRequest;
import com.workshop.dto.equipment.EquipmentDTO;
import com.workshop.dto.equipment.EquipmentStatusChangeRequest;
import com.workshop.dto.equipment.EquipmentUpdateRequest;
import com.workshop.entity.EquipmentStatusHistory;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.service.EquipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 设备管理控制器
 * 权限说明：
 * - 查看：所有已登录用户
 * - 创建/修改/状态变更：ADMIN、MANAGER
 * - 删除：仅ADMIN
 */
@RestController
@RequestMapping("/api/equipments")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    /**
     * 获取所有设备（所有已登录用户可访问）
     */
    @GetMapping
    public ApiResponse<List<EquipmentDTO>> getAllEquipments(
            @RequestParam(required = false) EquipmentStatus status) {
        List<EquipmentDTO> equipments;
        if (status != null) {
            equipments = equipmentService.getEquipmentsByStatus(status);
        } else {
            equipments = equipmentService.getAllEquipments();
        }
        return ApiResponse.success(equipments);
    }

    /**
     * 根据ID获取设备（所有已登录用户可访问）
     */
    @GetMapping("/{id}")
    public ApiResponse<EquipmentDTO> getEquipmentById(@PathVariable Long id) {
        return ApiResponse.success(equipmentService.getEquipmentById(id));
    }

    /**
     * 根据编号获取设备（所有已登录用户可访问）
     */
    @GetMapping("/code/{code}")
    public ApiResponse<EquipmentDTO> getEquipmentByCode(@PathVariable String code) {
        return ApiResponse.success(equipmentService.getEquipmentByCode(code));
    }

    /**
     * 创建设备（仅ADMIN、MANAGER可操作）
     */
    @PostMapping
    @SaCheckRole(value = {"ADMIN", "MANAGER"}, mode = cn.dev33.satoken.annotation.SaMode.OR)
    public ApiResponse<EquipmentDTO> createEquipment(@Valid @RequestBody EquipmentCreateRequest request) {
        return ApiResponse.success("设备创建成功", equipmentService.createEquipment(request));
    }

    /**
     * 更新设备（仅ADMIN、MANAGER可操作）
     */
    @PutMapping("/{id}")
    @SaCheckRole(value = {"ADMIN", "MANAGER"}, mode = cn.dev33.satoken.annotation.SaMode.OR)
    public ApiResponse<EquipmentDTO> updateEquipment(
            @PathVariable Long id,
            @Valid @RequestBody EquipmentUpdateRequest request) {
        return ApiResponse.success("设备更新成功", equipmentService.updateEquipment(id, request));
    }

    /**
     * 变更设备状态（所有已登录用户可操作，OPERATOR也有equipment:status权限）
     */
    @PutMapping("/{id}/status")
    public ApiResponse<EquipmentDTO> changeEquipmentStatus(
            @PathVariable Long id,
            @Valid @RequestBody EquipmentStatusChangeRequest request) {
        return ApiResponse.success("设备状态变更成功", equipmentService.changeEquipmentStatus(id, request));
    }

    /**
     * 删除设备（仅ADMIN可操作）
     */
    @DeleteMapping("/{id}")
    @SaCheckRole("ADMIN")
    public ApiResponse<Void> deleteEquipment(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return ApiResponse.success("设备删除成功", null);
    }

    /**
     * 获取设备状态历史（所有已登录用户可访问）
     */
    @GetMapping("/{id}/status-history")
    public ApiResponse<List<EquipmentStatusHistory>> getStatusHistory(@PathVariable Long id) {
        return ApiResponse.success(equipmentService.getStatusHistory(id));
    }
}
