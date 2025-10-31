package com.szu.alumni.component.repository.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * 数据访问层自动配置类
 * 自动扫描Mapper接口
 * 
 * @author SmartAlumniRecord
 */
@Configuration
@MapperScan("com.szu.alumni.component.repository.mapper")
public class RepositoryAutoConfiguration {
    // 配置Mapper接口扫描路径
    // 所有继承BaseMapper的接口都会被自动注册
}

