package com.workshop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日效率历史实体
 * 记录每天的生产效率数据，用于历史趋势统计
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("daily_efficiency_history")
public class DailyEfficiencyHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private LocalDate recordDate;       // 记录日期

    private BigDecimal avgEfficiency;   // 当日平均效率

    private Integer completedOrders;    // 当日完成工单数

    private Integer totalOutput;        // 当日总产量

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;    // 创建时间
}
