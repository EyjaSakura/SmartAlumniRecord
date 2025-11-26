package com.szu.alumni.component.feign.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * Component Feign自动配置类
 * 自动启用Feign客户端扫描，无需在启动类手动添加@EnableFeignClients注解
 * 
 * 功能：
 * 1. 自动扫描 com.szu.alumni.component.feign.client 包下的所有Feign客户端
 * 2. 自动注册Feign客户端到Spring容器
 * 3. 引入component-feign依赖的服务会自动启用Feign功能
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@AutoConfiguration
@EnableFeignClients(basePackages = "com.szu.alumni.component.feign.client")
@ComponentScan(basePackages = "com.szu.alumni.component.feign")
public class ComponentFeignAutoConfiguration {

    public ComponentFeignAutoConfiguration() {
        log.info("Component Feign自动配置已启用");
        log.info("Feign客户端扫描包: com.szu.alumni.component.feign.client");
    }
}

