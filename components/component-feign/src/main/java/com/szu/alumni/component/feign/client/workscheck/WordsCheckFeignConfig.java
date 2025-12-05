package com.szu.alumni.component.feign.client.workscheck;

import feign.Request;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * 敏感词检测Feign配置
 * 自定义超时时间（第三方API可能响应较慢）
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Configuration
public class WordsCheckFeignConfig {

    /**
     * 配置超时时间
     * 连接超时：10秒
     * 读取超时：30秒
     * 第三方API响应时间可能较长，设置更长的超时时间
     */
    @Bean
    public Request.Options wordsCheckOptions() {
        return new Request.Options(
            10, TimeUnit.SECONDS,  // 连接超时
            30, TimeUnit.SECONDS,  // 读取超时
            true  // 跟随重定向
        );
    }
}

