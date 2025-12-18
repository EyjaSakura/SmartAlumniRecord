package com.szu.alumni.framework.retrofit.config;

import com.github.lianjiatech.retrofit.spring.boot.log.LoggingInterceptor;
import com.szu.alumni.framework.retrofit.interceptor.JsonLoggingInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Primary;

/**
 * Retrofit 自动配置类
 * 
 * <p>功能说明：
 * <ul>
 *   <li>扫描 Retrofit 相关组件（拦截器、配置类等）</li>
 *   <li>注册自定义日志拦截器</li>
 *   <li>提供 Retrofit 基础设施自动装配</li>
 * </ul>
 * 
 * <p>使用说明：
 * <ul>
 *   <li>框架会自动扫描并加载此配置类</li>
 *   <li>业务模块只需引入 framework-retrofit 依赖即可使用</li>
 *   <li>业务模块可通过 @RetrofitClient 注解定义 HTTP 客户端</li>
 * </ul>
 *
 * @author SZU Alumni Team
 * @since 1.0.0
 */
@Slf4j
@AutoConfiguration
@ComponentScan(basePackages = {
        "com.szu.alumni.framework.retrofit.interceptor",
        "com.szu.alumni.framework.retrofit.config"
})
public class RetrofitAutoConfiguration {

    public RetrofitAutoConfiguration() {
        log.info("=== Retrofit 框架初始化 ===");
    }

    /**
     * 注册自定义 JSON 格式日志拦截器
     * 
     * <p>使用 @Primary 确保优先使用自定义实现
     * <p>该拦截器会以 JSON 格式输出请求和响应日志，便于排查问题
     */
    @Bean
    @Primary
    @ConditionalOnMissingBean
    public LoggingInterceptor retrofitLoggingInterceptor() {
        log.info("注册 Retrofit 自定义日志拦截器: JsonLoggingInterceptor");
        return new JsonLoggingInterceptor();
    }
}

