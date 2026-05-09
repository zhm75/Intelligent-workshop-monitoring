package com.workshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workshop.entity.WorkOrderStatusHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工单状态历史Mapper
 */
@Mapper
public interface WorkOrderStatusHistoryMapper extends BaseMapper<WorkOrderStatusHistory> {
}
