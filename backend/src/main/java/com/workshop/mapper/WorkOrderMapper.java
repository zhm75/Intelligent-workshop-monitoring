package com.workshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workshop.entity.WorkOrder;
import com.workshop.entity.enums.WorkOrderStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 工单Mapper
 */
@Mapper
public interface WorkOrderMapper extends BaseMapper<WorkOrder> {

    /**
     * 按状态统计工单数量
     */
    @Select("SELECT COUNT(*) FROM work_order WHERE status = #{status}")
    long countByStatus(WorkOrderStatus status);

    /**
     * 统计指定时间段内完成工单的实际产量总和
     */
    @Select("SELECT COALESCE(SUM(actual_quantity), 0) FROM work_order WHERE status = 'COMPLETED' AND actual_end_time BETWEEN #{start} AND #{end}")
    Long sumActualQuantityByCompletedBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 获取产量统计数据
     */
    @Select("SELECT DATE(w.actual_end_time) as date, e.code as equipmentCode, e.name as equipmentName, " +
            "SUM(w.planned_quantity) as plannedQuantity, SUM(w.actual_quantity) as actualQuantity, COUNT(w.id) as completedOrders " +
            "FROM work_order w JOIN equipment e ON w.equipment_id = e.id " +
            "WHERE w.status = 'COMPLETED' AND w.actual_end_time BETWEEN #{start} AND #{end} " +
            "GROUP BY DATE(w.actual_end_time), e.id ORDER BY date")
    List<Map<String, Object>> getProductionStats(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 按设备获取产量统计数据
     */
    @Select("SELECT DATE(w.actual_end_time) as date, e.code as equipmentCode, e.name as equipmentName, " +
            "SUM(w.planned_quantity) as plannedQuantity, SUM(w.actual_quantity) as actualQuantity, COUNT(w.id) as completedOrders " +
            "FROM work_order w JOIN equipment e ON w.equipment_id = e.id " +
            "WHERE w.status = 'COMPLETED' AND w.actual_end_time BETWEEN #{start} AND #{end} AND e.id = #{equipmentId} " +
            "GROUP BY DATE(w.actual_end_time), e.id ORDER BY date")
    List<Map<String, Object>> getProductionStatsByEquipment(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("equipmentId") Long equipmentId);
}
