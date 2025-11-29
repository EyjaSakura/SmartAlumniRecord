package com.szu.alumni.application.agent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI服务启动类
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@SpringBootApplication(scanBasePackages = "com.szu.alumni")
public class AgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentApplication.class, args);
        log.info("【 AI服务启动成功！端口：9003 】");
    }
}

