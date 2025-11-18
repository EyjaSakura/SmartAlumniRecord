package com.szu.alumni.component.auth.utils;

import com.szu.alumni.component.common.cache.TokenInfo;
import com.szu.alumni.framework.auth.util.DeviceInfo;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TokenUtil {
    public static TokenInfo getTokenInfo(DeviceInfo deviceInfo, String token) {
        long currentTime = System.currentTimeMillis();

        // 构建Token信息
        return TokenInfo.builder()
                .token(token)
                .deviceId(deviceInfo.getDeviceId())
                .deviceType(deviceInfo.getDeviceType())
                .deviceName(deviceInfo.getDeviceName())
                .loginTime(currentTime)
                .lastAccessTime(currentTime)
                .ip(deviceInfo.getIp())
                .build();
    }
}
