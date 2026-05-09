package com.workshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workshop.entity.Equipment;
import com.workshop.entity.enums.EquipmentStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 设备Mapper
 */
@Mapper
public interface EquipmentMapper extends BaseMapper<Equipment> {

    /**
     * 按状态统计设备数量
     */
    @Select("SELECT COUNT(*) FROM equipment WHERE status = #{status}")
    long countByStatus(EquipmentStatus status);

    /**
     * 统计今日总产量
     */
    @Select("SELECT COALESCE(SUM(today_output), 0) FROM equipment")
    Long sumTodayOutput();
}
