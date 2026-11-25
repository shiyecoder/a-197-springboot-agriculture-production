package com.farm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API 网关启动入口（端口 9090）
 * - 反向代理：/api/auth/** -> smart-farm-auth, /api/** -> smart-farm-service
 * - 全局鉴权：JWT 校验（白名单：/api/auth/login /api/auth/register /api/file/**）
 * - 用户下传：校验通过后注入 X-User-Id / X-User-Name 给下游服务
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
        System.out.println("\n=== smart-farm-gateway 启动成功 端口:9090 ===");
    }
}
