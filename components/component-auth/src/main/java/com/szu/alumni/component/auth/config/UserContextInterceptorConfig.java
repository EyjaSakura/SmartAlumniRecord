package com.szu.alumni.component.auth.config;

import com.szu.alumni.component.auth.interceptor.UserContextInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 用户上下文拦截器配置
 * 自动注册用户上下文拦截器到所有下游服务
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Configuration
public class UserContextInterceptorConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        // 注册用户上下文拦截器
        registry.addInterceptor(new UserContextInterceptor())
                .addPathPatterns("/**") // 拦截所有请求
                .order(1); // 设置拦截器优先级
        
        log.info("用户上下文拦截器已注册");
    }
}

