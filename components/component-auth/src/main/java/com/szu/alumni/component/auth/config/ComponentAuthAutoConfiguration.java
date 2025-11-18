package com.szu.alumni.component.auth.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 权限组件自动配置类
 * 自动扫描并注册权限相关的Bean
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Configuration
@EnableAspectJAutoProxy  // 启用AOP代理
@EnableConfigurationProperties(TokenProperties.class)  // 启用Token配置属性
@ComponentScan(basePackages = "com.szu.alumni.component.auth")
public class ComponentAuthAutoConfiguration {

    public ComponentAuthAutoConfiguration() {
        log.info("权限组件自动配置已加载");
    }
}

