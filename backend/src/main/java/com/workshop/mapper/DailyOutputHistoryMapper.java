package com.workshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workshop.entity.DailyOutputHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

/**
 * 每日产量历史Mapper
 */
@Mapper
public interface DailyOutputHistoryMapper extends BaseMapper<DailyOutputHistory> {

    /**
     * 查询指定日期的总产量
     */
    @Select("SELECT COALESCE(SUM(output_count), 0) FROM daily_output_history WHERE record_date = #{date}")
    Integer sumOutputByDate(@Param("date") LocalDate date);
}
