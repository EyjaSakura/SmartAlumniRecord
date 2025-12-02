package com.szu.alumni.framework.excel.config;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 14:45
 */
import com.szu.alumni.framework.excel.handler.DictConverter;
import com.szu.alumni.framework.excel.resolver.ExcelMethodArgumentResolver;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Excel自动配置类
 * 在Spring Boot启动时自动注册Excel参数解析器
 *
 * @author Excel Core Service
 * @since 1.0.0
 */
@Configuration
@ConditionalOnWebApplication
public class ExcelAutoConfiguration implements WebMvcConfigurer {
    @Bean
    public DictConverter dictConverter(){
        return new DictConverter();
    }

    /**
     * 注册自定义参数解析器
     * 将ExcelMethodArgumentResolver添加到Spring MVC的解析器链中
     */
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new ExcelMethodArgumentResolver());
    }
}
