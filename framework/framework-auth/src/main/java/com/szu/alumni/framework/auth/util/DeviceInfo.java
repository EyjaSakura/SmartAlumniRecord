package com.szu.alumni.framework.auth.util;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 设备信息实体
 * 存储设备相关的详细信息
 *
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * Token字符串
     */
    private String token;

    /**
     * 设备类型：WEB、MOBILE、TABLET
     */
    private String deviceType;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 操作系统
     */
    private String os;

    /**
     * 浏览器
     */
    private String browser;

    /**
     * 登录时间（时间戳，毫秒）
     */
    @Builder.Default
    private Long loginTime = System.currentTimeMillis();

    /**
     * 最后访问时间（时间戳，毫秒）
     */
    @Builder.Default
    private Long lastAccessTime = System.currentTimeMillis();

    /**
     * 登录IP地址
     */
    private String ip;

    /**
     * 登录地点
     */
    private String location;
}

