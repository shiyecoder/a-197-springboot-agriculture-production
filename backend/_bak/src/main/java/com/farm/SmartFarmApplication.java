package com.farm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 应用启动入口
 * 设施农业智慧生产大数据平台 - 后端
 */
@SpringBootApplication
@MapperScan("com.farm.mapper")
@EnableScheduling
public class SmartFarmApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartFarmApplication.class, args);
        System.out.println("\n=== 设施农业智慧生产大数据平台后端启动成功 端口:9090 ===");
    }
}
