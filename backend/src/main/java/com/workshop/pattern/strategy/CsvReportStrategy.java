package com.workshop.pattern.strategy;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * CSV报表生成策略
 */
@Component
public class CsvReportStrategy implements ReportGenerationStrategy {

    @Override
    public String getStrategyName() {
        return "csv";
    }

    @Override
    public String getFileExtension() {
        return ".csv";
    }

    @Override
    public String getContentType() {
        return "text/csv;charset=UTF-8";
    }

    /**
     * 生成CSV格式报表
     */
    @Override
    public byte[] generate(String title, List<String> headers, List<Map<String, Object>> data) {
        StringBuilder sb = new StringBuilder();

        // BOM for UTF-8 Excel compatibility
        sb.append('\uFEFF');

        // 表头
        sb.append(headers.stream().map(this::escapeCsv).collect(Collectors.joining(","))).append("\n");

        // 数据
        for (Map<String, Object> row : data) {
            String line = headers.stream()
                    .map(h -> {
                        Object value = row.get(h);
                        return value != null ? escapeCsv(value.toString()) : "";
                    })
                    .collect(Collectors.joining(","));
            sb.append(line).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 转义CSV特殊字符
     */
    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
