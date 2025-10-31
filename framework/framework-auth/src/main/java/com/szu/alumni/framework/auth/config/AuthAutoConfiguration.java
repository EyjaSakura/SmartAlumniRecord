package com.szu.alumni.framework.auth.config;

import com.szu.alumni.framework.auth.jwt.JwtProperties;
import com.szu.alumni.framework.auth.jwt.JwtUtil;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 认证授权自动配置类
 * 自动配置JWT工具类和属性
 * 
 * @author SmartAlumniRecord
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class AuthAutoConfiguration {

    /**
     * 注册JwtUtil工具类到Spring容器
     * 
     * @param jwtProperties JWT配置属性
     * @return JwtUtil实例
     */
    @Bean
    public JwtUtil jwtUtil(JwtProperties jwtProperties) {
        return new JwtUtil(jwtProperties);
    }
}

