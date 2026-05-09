package com.workshop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日产量历史实体
 * 记录每天的设备产量数据，用于历史趋势统计
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("daily_output_history")
public class DailyOutputHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long equipmentId;           // 设备ID

    private String equipmentCode;       // 设备编号

    private String equipmentName;       // 设备名称

    private LocalDate recordDate;       // 记录日期

    private Integer outputCount;        // 当日产量

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;    // 创建时间
}
