package com.workshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workshop.entity.DailyEfficiencyHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 每日效率历史Mapper
 */
@Mapper
public interface DailyEfficiencyHistoryMapper extends BaseMapper<DailyEfficiencyHistory> {

    /**
     * 查询指定日期的平均效率
     */
    @Select("SELECT avg_efficiency FROM daily_efficiency_history WHERE record_date = #{date}")
    BigDecimal getEfficiencyByDate(@Param("date") LocalDate date);
}
