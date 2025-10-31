package com.szu.alumni.application.community;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 社区服务启动类
 * 使用@MapperScan扫描MyBatis的Mapper接口
 * 
 * @author SmartAlumniRecord
 */
@SpringBootApplication(scanBasePackages = "com.szu.alumni")
@MapperScan("com.szu.alumni.component.repository.mapper")
public class CommunityApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommunityApplication.class, args);
        System.out.println("=====================================");
        System.out.println("=== 社区服务启动成功！端口：9002 ===");
        System.out.println("=====================================");
    }
}

