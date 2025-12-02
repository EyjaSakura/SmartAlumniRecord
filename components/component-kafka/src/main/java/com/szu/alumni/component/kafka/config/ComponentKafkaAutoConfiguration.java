package com.szu.alumni.component.kafka.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Component Kafka 自动配置
 * 启用组件扫描，自动注册 Kafka 生产者和消费者
 * 
 * @author SmartAlumniRecord
 */
@Configuration
@ComponentScan(basePackages = {
    "com.szu.alumni.component.kafka.post.producer",
    "com.szu.alumni.component.kafka.post.consumer"
})
public class ComponentKafkaAutoConfiguration {
    // 自动扫描配置，无需额外 Bean 定义
}

