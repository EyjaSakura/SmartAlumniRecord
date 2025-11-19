package com.szu.alumni.component.aop.config;

import com.szu.alumni.component.cache.config.ComponentCacheAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.context.annotation.ComponentScan;

/**
 * AOP组件自动配置类
 * 自动扫描并注册AOP相关的切面和工具类
 * <p>
 * 确保在 component-cache 自动配置之后加载，以便能够注入 RedisClient 和 CacheAsyncHelper
 * <p>
 * 条件：只有在存在 AspectJ 相关类时才加载（避免在网关等不需要AOP的模块中加载）
 * 
 * @author SmartAlumniRecord
 */
@AutoConfiguration
@AutoConfigureAfter(ComponentCacheAutoConfiguration.class)
@ComponentScan(basePackages = "com.szu.alumni.component.aop")
public class ComponentAopAutoConfiguration {

}

