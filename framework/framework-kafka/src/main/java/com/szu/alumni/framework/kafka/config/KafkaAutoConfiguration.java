package com.szu.alumni.framework.kafka.config;

import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;

/**
 * Kafka 自动配置类
 * 提供通用的 Kafka 配置
 * 
 * @author SmartAlumniRecord
 */
@EnableKafka
@Configuration
public class KafkaAutoConfiguration {

    /**
     * 配置 Kafka 监听容器工厂
     * 支持批量消费和手动提交
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            KafkaProperties kafkaProperties) {
        
        ConcurrentKafkaListenerContainerFactory<String, Object> factory = 
                new ConcurrentKafkaListenerContainerFactory<>();
        
        // 设置消费者工厂
        ConsumerFactory<String, Object> consumerFactory = 
                new DefaultKafkaConsumerFactory<>(kafkaProperties.buildConsumerProperties(null));
        factory.setConsumerFactory(consumerFactory);
        
        // 批量消费
        factory.setBatchListener(true);
        
        // 手动提交
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL);
        
        // 并发数
        factory.setConcurrency(3);
        
        return factory;
    }
}

