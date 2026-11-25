package com.farm.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * service 模块：上传文件静态资源映射
 * （CORS 与 鉴权 已由网关统一处理；用户上下文由 HeaderUserFilter 注入）
 */
@Configuration
public class ServiceWebConfig implements WebMvcConfigurer {

    @Value("${farm.upload.base-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/file/**")
                .addResourceLocations("file:" + uploadDir + "/");
    }
}
