package com.szu.alumni.component.common.cache;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Token信息实体
 * 存储Token相关的详细信息
 *
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Token字符串
     */
    private String token;

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 设备类型：WEB、MOBILE、TABLET
     */
    private String deviceType;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 登录时间（时间戳，毫秒）
     */
    private Long loginTime;

    /**
     * 最后访问时间（时间戳，毫秒）
     */
    private Long lastAccessTime;

    /**
     * 登录IP地址
     */
    private String ip;

    /**
     * 用户代理信息
     */
    private String userAgent;
}

