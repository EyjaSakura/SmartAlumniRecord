package com.szu.alumni.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * 网关服务启动类
 * 
 * 注意：Gateway基于WebFlux，排除使用Servlet的GlobalExceptionHandler
 * 
 * @author SmartAlumniRecord
 */
@SpringBootApplication
@ComponentScan(
    basePackages = "com.szu.alumni",
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = com.szu.alumni.framework.base.exception.GlobalExceptionHandler.class
    )
)
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
        System.out.println("=====================================");
        System.out.println("=== 网关服务启动成功！端口：9000 ===");
        System.out.println("=====================================");
    }
}

