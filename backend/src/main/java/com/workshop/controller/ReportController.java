package com.workshop.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.workshop.common.ApiResponse;
import com.workshop.dto.report.EfficiencyReportDTO;
import com.workshop.dto.report.ProductionReportDTO;
import com.workshop.pattern.strategy.ReportGenerationStrategy;
import com.workshop.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 报表控制器
 * 权限说明：仅ADMIN、MANAGER可访问
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@SaCheckRole(value = {"ADMIN", "MANAGER"}, mode = SaMode.OR)
public class ReportController {

    private final ReportService reportService;

    /**
     * 获取产量报表数据
     */
    @GetMapping("/production")
    public ApiResponse<List<ProductionReportDTO>> getProductionReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long equipmentId) {
        return ApiResponse.success(reportService.getProductionReport(startDate, endDate, equipmentId));
    }

    /**
     * 获取设备效率报表数据
     */
    @GetMapping("/efficiency")
    public ApiResponse<List<EfficiencyReportDTO>> getEfficiencyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResponse.success(reportService.getEfficiencyReport(startDate, endDate));
    }


    /**
     * 导出产量报表
     */
    @GetMapping("/production/export")
    public ResponseEntity<byte[]> exportProductionReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(defaultValue = "excel") String format) {

        byte[] data = reportService.exportProductionReport(startDate, endDate, equipmentId, format);
        ReportGenerationStrategy strategy = reportService.getStrategy(format);

        String filename = "production_report_" + startDate + "_" + endDate + strategy.getFileExtension();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(strategy.getContentType()))
                .body(data);
    }

    /**
     * 导出效率报表
     */
    @GetMapping("/efficiency/export")
    public ResponseEntity<byte[]> exportEfficiencyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "excel") String format) {

        byte[] data = reportService.exportEfficiencyReport(startDate, endDate, format);
        ReportGenerationStrategy strategy = reportService.getStrategy(format);

        String filename = "efficiency_report_" + startDate + "_" + endDate + strategy.getFileExtension();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(strategy.getContentType()))
                .body(data);
    }
}
