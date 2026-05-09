package com.workshop.pattern.strategy;

import com.workshop.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报表策略上下文（策略模式）
 * 管理所有报表生成策略，根据格式选择对应策略
 */
@Component
public class ReportStrategyContext {

    // 格式 -> 策略 映射
    private final Map<String, ReportGenerationStrategy> strategies = new HashMap<>();

    // 构造时注入所有策略
    public ReportStrategyContext(List<ReportGenerationStrategy> strategyList) {
        for (ReportGenerationStrategy strategy : strategyList) {
            strategies.put(strategy.getStrategyName(), strategy);
        }
    }

    // 获取指定格式的策略
    public ReportGenerationStrategy getStrategy(String type) {
        ReportGenerationStrategy strategy = strategies.get(type.toLowerCase());
        if (strategy == null) {
            throw new BusinessException("不支持的报表格式: " + type);
        }
        return strategy;
    }

    // 生成报表
    public byte[] generateReport(String type, String title, List<String> headers, List<Map<String, Object>> data) {
        return getStrategy(type).generate(title, headers, data);
    }
}
