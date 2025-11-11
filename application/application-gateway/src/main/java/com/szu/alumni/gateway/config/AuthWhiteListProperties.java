package com.szu.alumni.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 认证白名单配置
 * 从Nacos配置中心读取白名单路径
 * 支持动态刷新（@RefreshScope）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "gateway.auth.whitelist")
public class AuthWhiteListProperties {

    /**
     * 白名单路径列表
     * 这些路径不需要进行Token认证
     */
    private List<String> paths = new ArrayList<>();

    /**
     * 是否启用白名单
     * 默认启用
     */
    private Boolean enabled = true;
}

