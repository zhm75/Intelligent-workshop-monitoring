package com.workshop.pattern.strategy;

import java.util.List;
import java.util.Map;

/**
 * 报表生成策略接口（策略模式）
 * 不同格式的报表由不同的策略实现
 */
public interface ReportGenerationStrategy {

    // 获取策略名称（如excel、csv）
    String getStrategyName();

    // 获取文件扩展名
    String getFileExtension();

    // 获取Content-Type
    String getContentType();

    /**
     * 生成报表
     * @param title 报表标题
     * @param headers 表头
     * @param data 数据
     * @return 报表字节数组
     */
    byte[] generate(String title, List<String> headers, List<Map<String, Object>> data);
}
