package com.szu.alumni.component.retrofit.config;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitScan;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * Retrofit 组件自动配置类
 * 
 * <p>功能说明：
 * <ul>
 *   <li>自动扫描 Retrofit 业务组件包</li>
 *   <li>启用 BaseUrlProperties 配置类</li>
 *   <li>自动注册 BaseUrl 管理、响应码适配等业务组件</li>
 * </ul>
 * 
 * <p>使用说明：
 * <ul>
 *   <li>基于 Spring Boot 自动装配机制</li>
 *   <li>业务模块只需引入 component-retrofit 依赖即可使用</li>
 *   <li>无需手动配置，自动扫描并注册所有组件</li>
 * </ul>
 *
 * @author SZU Alumni Team
 * @since 1.0.0
 */
@Slf4j
@AutoConfiguration
@ComponentScan(basePackages = {
        "com.szu.alumni.component.retrofit.adapter",
        "com.szu.alumni.component.retrofit.config",
        "com.szu.alumni.component.retrofit.client"
})
@RetrofitScan(basePackages = {
        "com.szu.alumni.component.retrofit.client"
})
public class RetrofitComponentAutoConfiguration {

    public RetrofitComponentAutoConfiguration() {
        log.info("=== Retrofit 业务组件初始化 ===");
        log.info("已扫描包：adapter, config, client");
    }
}

