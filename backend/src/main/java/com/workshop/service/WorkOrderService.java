package com.workshop.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workshop.common.PageResult;
import com.workshop.dto.workorder.*;
import com.workshop.entity.Equipment;
import com.workshop.entity.User;
import com.workshop.entity.WorkOrder;
import com.workshop.entity.WorkOrderStatusHistory;
import com.workshop.entity.enums.EquipmentStatus;
import com.workshop.entity.enums.UserRole;
import com.workshop.entity.enums.WorkOrderStatus;
import com.workshop.exception.BusinessException;
import com.workshop.exception.ResourceNotFoundException;
import com.workshop.mapper.EquipmentMapper;
import com.workshop.mapper.UserMapper;
import com.workshop.mapper.WorkOrderMapper;
import com.workshop.mapper.WorkOrderStatusHistoryMapper;
import com.workshop.pattern.state.WorkOrderState;
import com.workshop.pattern.state.WorkOrderStateFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 工单服务
 * 处理工单全生命周期管理，使用状态模式管理工单状态转换
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderStatusHistoryMapper statusHistoryMapper;
    private final EquipmentMapper equipmentMapper;
    private final UserMapper userMapper;
    private final WorkOrderStateFactory stateFactory;  // 状态模式
    private final AtomicLong orderSequence = new AtomicLong(0);  // 工单序号生成器

    /**
     * 分页查询工单
     * ADMIN和MANAGER可以查看所有工单
     * OPERATOR只能查看分配给自己的工单
     */
    public PageResult<WorkOrderDTO> getWorkOrders(WorkOrderStatus status, int page, int size) {
        Page<WorkOrder> pageParam = new Page<>(page + 1, size);
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(status != null, WorkOrder::getStatus, status)
                .orderByDesc(WorkOrder::getCreatedAt);

        // 获取当前登录用户信息，判断角色
        Long currentUserId = StpUtil.getLoginIdAsLong();
        User currentUser = userMapper.selectById(currentUserId);
        
        // 如果是操作员，只能查看分配给自己的工单
        if (currentUser != null && currentUser.getRole() == UserRole.OPERATOR) {
            wrapper.eq(WorkOrder::getOperatorId, currentUserId);
        }

        Page<WorkOrder> result = workOrderMapper.selectPage(pageParam, wrapper);
        List<WorkOrderDTO> dtos = result.getRecords().stream().map(this::toDTO).collect(Collectors.toList());
        return PageResult.of(dtos, result.getTotal(), page, size);
    }

    // 获取工单详情
    public WorkOrderDTO getWorkOrderById(Long id) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw new ResourceNotFoundException("工单不存在: " + id);
        }
        return toDTO(workOrder);
    }

    // 创建工单
    @Transactional
    public WorkOrderDTO createWorkOrder(WorkOrderCreateRequest request) {
        WorkOrder workOrder = WorkOrder.builder()
                .orderNo(generateOrderNo())
                .productName(request.getProductName())
                .plannedQuantity(request.getPlannedQuantity())
                .status(WorkOrderStatus.PENDING)
                .plannedStartTime(request.getPlannedStartTime())
                .plannedEndTime(request.getPlannedEndTime())
                .remark(request.getRemark())
                .build();

        workOrderMapper.insert(workOrder);
        recordStatusHistory(workOrder.getId(), null, WorkOrderStatus.PENDING, "创建工单");
        log.info("创建工单成功: {}", workOrder.getOrderNo());
        return toDTO(workOrder);
    }

    /**
     * 派发工单
     * 使用状态模式处理状态转换
     */
    @Transactional
    public WorkOrderDTO dispatchWorkOrder(Long id, WorkOrderDispatchRequest request) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw new ResourceNotFoundException("工单不存在: " + id);
        }

        // 检查设备状态
        Equipment equipment = equipmentMapper.selectById(request.getEquipmentId());
        if (equipment == null) {
            throw new ResourceNotFoundException("设备不存在: " + request.getEquipmentId());
        }
        if (equipment.getStatus() == EquipmentStatus.FAULT) {
            throw new BusinessException("设备故障中，无法派发工单");
        }

        // 使用状态模式处理派发
        WorkOrderStatus oldStatus = workOrder.getStatus();
        WorkOrderState state = stateFactory.getState(oldStatus);
        state.dispatch(workOrder, request.getEquipmentId(), request.getOperatorId());

        workOrderMapper.updateById(workOrder);
        recordStatusHistory(workOrder.getId(), oldStatus, workOrder.getStatus(), "派发工单");
        log.info("派发工单成功: {}", workOrder.getOrderNo());
        return toDTO(workOrder);
    }

    // 开始工单
    @Transactional
    public WorkOrderDTO startWorkOrder(Long id) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw new ResourceNotFoundException("工单不存在: " + id);
        }

        WorkOrderStatus oldStatus = workOrder.getStatus();
        WorkOrderState state = stateFactory.getState(oldStatus);
        state.start(workOrder);

        workOrderMapper.updateById(workOrder);
        recordStatusHistory(workOrder.getId(), oldStatus, workOrder.getStatus(), "开始工单");
        log.info("开始工单成功: {}", workOrder.getOrderNo());
        return toDTO(workOrder);
    }

    // 完成工单
    @Transactional
    public WorkOrderDTO completeWorkOrder(Long id, WorkOrderCompleteRequest request) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw new ResourceNotFoundException("工单不存在: " + id);
        }

        WorkOrderStatus oldStatus = workOrder.getStatus();
        WorkOrderState state = stateFactory.getState(oldStatus);
        state.complete(workOrder, request.getActualQuantity());

        workOrderMapper.updateById(workOrder);
        recordStatusHistory(workOrder.getId(), oldStatus, workOrder.getStatus(), "完成工单");
        log.info("完成工单成功: {}", workOrder.getOrderNo());
        return toDTO(workOrder);
    }

    // 取消工单
    @Transactional
    public WorkOrderDTO cancelWorkOrder(Long id, String reason) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw new ResourceNotFoundException("工单不存在: " + id);
        }

        WorkOrderStatus oldStatus = workOrder.getStatus();
        WorkOrderState state = stateFactory.getState(oldStatus);
        state.cancel(workOrder, reason);

        workOrderMapper.updateById(workOrder);
        recordStatusHistory(workOrder.getId(), oldStatus, workOrder.getStatus(), reason);
        log.info("取消工单成功: {}", workOrder.getOrderNo());
        return toDTO(workOrder);
    }

    // 获取工单状态历史
    public List<WorkOrderStatusHistory> getStatusHistory(Long workOrderId) {
        return statusHistoryMapper.selectList(
                new LambdaQueryWrapper<WorkOrderStatusHistory>()
                        .eq(WorkOrderStatusHistory::getWorkOrderId, workOrderId)
                        .orderByDesc(WorkOrderStatusHistory::getChangedAt));
    }

    // 统计指定状态的工单数量
    public long countByStatus(WorkOrderStatus status) {
        return workOrderMapper.countByStatus(status);
    }

    // 生成工单编号：WO + 日期 + 序号
    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long seq = orderSequence.incrementAndGet();
        return String.format("WO%s%04d", dateStr, seq % 10000);
    }

    // 记录状态变更历史（包含操作人信息）
    private void recordStatusHistory(Long workOrderId, WorkOrderStatus oldStatus, WorkOrderStatus newStatus, String remark) {
        // 获取当前登录用户信息
        Long operatorId = null;
        String operatorName = "系统";
        try {
            if (StpUtil.isLogin()) {
                operatorId = StpUtil.getLoginIdAsLong();
                User user = userMapper.selectById(operatorId);
                if (user != null) {
                    operatorName = user.getRealName();
                }
            }
        } catch (Exception e) {
            log.warn("获取当前用户信息失败", e);
        }

        WorkOrderStatusHistory history = WorkOrderStatusHistory.builder()
                .workOrderId(workOrderId)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .operatorId(operatorId)
                .operatorName(operatorName)
                .remark(remark)
                .build();
        statusHistoryMapper.insert(history);
    }

    // 转换为DTO，填充设备名称和操作员名称
    private WorkOrderDTO toDTO(WorkOrder workOrder) {
        WorkOrderDTO dto = WorkOrderDTO.fromEntity(workOrder);
        if (workOrder.getEquipmentId() != null) {
            Equipment e = equipmentMapper.selectById(workOrder.getEquipmentId());
            if (e != null) dto.setEquipmentName(e.getName());
        }
        if (workOrder.getOperatorId() != null) {
            User u = userMapper.selectById(workOrder.getOperatorId());
            if (u != null) dto.setOperatorName(u.getRealName());
        }
        return dto;
    }
}
