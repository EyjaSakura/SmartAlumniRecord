package com.szu.alumni.application.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI服务启动类
 * 
 * @author SmartAlumniRecord
 */
@SpringBootApplication(scanBasePackages = "com.szu.alumni")
public class AgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentApplication.class, args);
        System.out.println("=====================================");
        System.out.println("=== AI服务启动成功！端口：9003 ===");
        System.out.println("=====================================");
    }
}

