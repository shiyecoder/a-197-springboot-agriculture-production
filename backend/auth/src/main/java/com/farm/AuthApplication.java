package com.farm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 鉴权服务启动入口（端口 9092）
 * 提供 /auth/** /user/** /role/** /menu/** 接口
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.farm.mapper")
public class AuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
        System.out.println("\n=== smart-farm-auth 启动成功 端口:9092 ===");
    }
}
