package com.szu.alumni.component.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Token配置属性
 * 从配置文件中读取Token相关配置
 *
 * @author SmartAlumniRecord
 */
@Data
@ConfigurationProperties(prefix = "token")
public class TokenProperties {

    /**
     * 登录模式：SINGLE（单点登录）或 MULTI（多设备登录）
     */
    private LoginMode loginMode = LoginMode.MULTI;

    /**
     * 最大设备数量（多设备模式）
     */
    private Integer maxDevices = 3;

    /**
     * Token刷新阈值（剩余时间小于此值时可以刷新，单位：毫秒）
     */
    private Long refreshThreshold = 24 * 60 * 60 * 1000L; // 1天

    /**
     * 是否记录登录历史
     */
    private Boolean recordLoginHistory = true;

    /**
     * 登录模式枚举
     */
    public enum LoginMode {
        /**
         * 单点登录：同一时间只能有一个有效Token
         */
        SINGLE,

        /**
         * 多设备登录：可以同时有多个有效Token
         */
        MULTI
    }
}

