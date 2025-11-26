package com.szu.alumni.application.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 认证服务启动类
 * 使用@MapperScan扫描MyBatis的Mapper接口
 * Feign客户端通过component-feign的自动配置类启用，无需手动添加@EnableFeignClients
 * 
 * @author SmartAlumniRecord
 */
@SpringBootApplication(scanBasePackages = "com.szu.alumni")
@MapperScan("com.szu.alumni.component.repository.mapper")
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
        System.out.println("=====================================");
        System.out.println("=== 认证服务启动成功！端口：9001 ===");
        System.out.println("=====================================");
    }
}

