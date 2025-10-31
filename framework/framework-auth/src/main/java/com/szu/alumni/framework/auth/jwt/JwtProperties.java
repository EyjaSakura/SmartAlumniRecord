package com.szu.alumni.framework.auth.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT配置属性
 * 从配置文件中读取JWT相关配置
 * 
 * @author SmartAlumniRecord
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * JWT密钥
     */
    private String secret = "SmartAlumniRecordSecretKeyForJWT2024";

    /**
     * JWT过期时间（单位：毫秒），默认7天
     */
    private Long expiration = 7 * 24 * 60 * 60 * 1000L;

    /**
     * Token请求头名称
     */
    private String header = "Authorization";

    /**
     * Token前缀
     */
    private String tokenPrefix = "Bearer ";
}

