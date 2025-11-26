package com.szu.alumni.framework.feign.config;

import feign.Logger;
import feign.Request;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Feign配置类
 * 提供Feign客户端的全局配置
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Configuration
public class FeignConfig {

    /**
     * Feign日志级别配置
     * NONE: 不记录日志（默认）
     * BASIC: 仅记录请求方法、URL、响应状态码及执行时间
     * HEADERS: 记录BASIC级别的信息，以及请求和响应的header
     * FULL: 记录所有请求和响应的明细，包括header、body、元数据
     * 
     * @return Logger.Level
     */
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }

    /**
     * Feign请求超时配置
     * connectTimeout: 连接超时时间
     * readTimeout: 读取超时时间
     * 
     * @return Request.Options
     */
    @Bean
    public Request.Options options() {
        // 连接超时5秒，读取超时10秒
        return new Request.Options(5L, TimeUnit.SECONDS, 10L, TimeUnit.SECONDS, true);
    }

    /**
     * Feign重试配置
     * 默认情况下，Feign会自动重试IOException，除非接口的返回类型为Response
     * 这里配置为不重试
     * 
     * @return Retryer
     */
    @Bean
    public Retryer feignRetryer() {
        // 不重试（生产环境建议使用合理的重试策略）
        return Retryer.NEVER_RETRY;
        
        // 如果需要重试，可以使用以下配置：
        // return new Retryer.Default(
        //     100,     // 重试间隔（毫秒）
        //     1000,    // 最大重试间隔（毫秒）
        //     3        // 最大重试次数
        // );
    }

    /**
     * Feign错误解码器
     * 用于自定义异常处理逻辑
     * 
     * @return ErrorDecoder
     */
    @Bean
    public ErrorDecoder errorDecoder() {
        return new FeignErrorDecoder();
    }
}

