package com.workshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workshop.entity.EquipmentStatusHistory;
import com.workshop.entity.enums.EquipmentStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备状态历史Mapper
 */
@Mapper
public interface EquipmentStatusHistoryMapper extends BaseMapper<EquipmentStatusHistory> {

    /**
     * 统计指定时间段内设备某状态的变更次数
     */
    @Select("SELECT COUNT(*) FROM equipment_status_history WHERE equipment_id = #{equipmentId} AND new_status = #{newStatus} AND changed_at BETWEEN #{start} AND #{end}")
    long countByEquipmentAndNewStatusAndChangedAtBetween(
            @Param("equipmentId") Long equipmentId,
            @Param("newStatus") EquipmentStatus newStatus,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    /**
     * 统计指定时间段内设备状态变更总次数
     */
    @Select("SELECT COUNT(*) FROM equipment_status_history WHERE equipment_id = #{equipmentId} AND changed_at BETWEEN #{start} AND #{end}")
    long countByEquipmentAndChangedAtBetween(
            @Param("equipmentId") Long equipmentId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    /**
     * 获取指定时间段内设备的状态历史记录（按时间排序）
     * 用于计算各状态的持续时长
     */
    @Select("SELECT * FROM equipment_status_history WHERE equipment_id = #{equipmentId} AND changed_at BETWEEN #{start} AND #{end} ORDER BY changed_at ASC")
    List<EquipmentStatusHistory> findByEquipmentAndChangedAtBetweenOrderByChangedAt(
            @Param("equipmentId") Long equipmentId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    /**
     * 获取指定时间之前设备的最后一条状态记录
     * 用于确定时间段开始时的初始状态
     */
    @Select("SELECT * FROM equipment_status_history WHERE equipment_id = #{equipmentId} AND changed_at < #{time} ORDER BY changed_at DESC LIMIT 1")
    EquipmentStatusHistory findLastBeforeTime(
            @Param("equipmentId") Long equipmentId,
            @Param("time") LocalDateTime time);
}
