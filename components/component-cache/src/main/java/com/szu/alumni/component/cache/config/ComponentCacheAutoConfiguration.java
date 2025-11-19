package com.szu.alumni.component.cache.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 缓存组件自动配置类
 * 自动扫描并注册缓存相关的Bean（RedisClient、CacheAsyncHelper等）
 * 
 * @author SmartAlumniRecord
 */
@AutoConfiguration
@ComponentScan(basePackages = "com.szu.alumni.component.cache")
public class ComponentCacheAutoConfiguration {

}

