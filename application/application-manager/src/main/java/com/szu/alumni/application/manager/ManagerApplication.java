package com.szu.alumni.application.manager;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 管理服务启动类
 * 使用@MapperScan扫描MyBatis的Mapper接口
 * 
 * @author SmartAlumniRecord
 */
@SpringBootApplication(scanBasePackages = "com.szu.alumni")
@MapperScan("com.szu.alumni.component.repository.mapper")
public class ManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ManagerApplication.class, args);
        System.out.println("=====================================");
        System.out.println("=== 管理服务启动成功！端口：9004 ===");
        System.out.println("=====================================");
    }
}

