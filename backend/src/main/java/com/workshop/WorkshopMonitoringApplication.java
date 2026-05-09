package com.workshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 智能车间监控平台启动类
 * @EnableScheduling 启用定时任务，用于设备数据模拟
 */
@SpringBootApplication
@EnableScheduling
public class WorkshopMonitoringApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkshopMonitoringApplication.class, args);
    }
}
