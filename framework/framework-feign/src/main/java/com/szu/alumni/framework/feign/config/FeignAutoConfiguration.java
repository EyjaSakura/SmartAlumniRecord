package com.szu.alumni.framework.feign.config;

import com.szu.alumni.framework.feign.interceptor.FeignRequestInterceptor;
import feign.Logger;
import feign.Request;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Feign自动配置类
 * 当项目中存在Feign相关类时，自动启用Feign配置
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@AutoConfiguration
@ConditionalOnClass(EnableFeignClients.class)
@Import({FeignConfig.class, FeignRequestInterceptor.class})
public class FeignAutoConfiguration {

    public FeignAutoConfiguration() {
        log.info("========================================");
        log.info("Feign远程调用框架初始化完成");
        log.info("========================================");
    }

    /**
     * 注册Feign配置Bean
     * 确保Feign配置在Spring容器中可用
     */
    @Bean
    public FeignConfig feignConfig() {
        return new FeignConfig();
    }

    /**
     * 注册Feign请求拦截器
     * 用于传递请求头信息
     */
    @Bean
    public FeignRequestInterceptor feignRequestInterceptor() {
        return new FeignRequestInterceptor();
    }
}

