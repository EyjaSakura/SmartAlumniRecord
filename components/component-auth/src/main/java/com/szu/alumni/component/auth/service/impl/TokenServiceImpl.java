package com.szu.alumni.component.auth.service.impl;

import com.szu.alumni.component.auth.config.TokenProperties;
import com.szu.alumni.component.auth.service.TokenService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.cache.TokenInfo;
import com.szu.alumni.framework.auth.jwt.JwtUtil;
import com.szu.alumni.framework.auth.util.DeviceInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Token管理服务实现类
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final JwtUtil jwtUtil;
    private final RedisClient redisClient;
    private final TokenProperties tokenProperties;

    @Override
    public void saveToken(Long userId, DeviceInfo deviceInfo) {
        String token = deviceInfo.getToken();
        String deviceId = deviceInfo.getDeviceId();

        // 1. 存储Token反向索引
        redisClient.set(CacheConstants.getTokenUserKey(token), userId, CacheConstants.ExpireTime.TOKEN_EXPIRE);

        // 2. 多设备模式：存储设备信息
        if (TokenProperties.LoginMode.MULTI.equals(tokenProperties.getLoginMode())) {
            // 获取当前设备列表
            String devicesKey = CacheConstants.getUserDevicesKey(userId);
            Set<String> deviceIds = redisClient.sget(devicesKey, String.class);
            if (deviceIds == null) {
                deviceIds = new HashSet<>();
            }

            // 检查设备数量限制
            int maxDevices = tokenProperties.getMaxDevices();
            if (deviceIds.size() >= maxDevices) {
                // 删除最旧的设备
                String oldestDeviceId = findOldestDevice(userId, deviceIds);
                kickDevice(userId, oldestDeviceId);
                log.info("设备数量超限，已删除最旧设备: userId={}, deviceId={}", userId, oldestDeviceId);
            }

            // 确保 loginTime 和 lastAccessTime 已设置
            if (deviceInfo.getLoginTime() == null) {
                deviceInfo.setLoginTime(System.currentTimeMillis());
            }
            if (deviceInfo.getLastAccessTime() == null) {
                deviceInfo.setLastAccessTime(System.currentTimeMillis());
            }

            String deviceKey = CacheConstants.getDeviceKey(userId, deviceId);
            redisClient.set(deviceKey, deviceInfo, CacheConstants.ExpireTime.TOKEN_EXPIRE);

            // 添加到设备列表
            redisClient.sset(devicesKey, Set.of(deviceId), CacheConstants.ExpireTime.TOKEN_EXPIRE);
        } else {
            // 单设备模式：存储Token信息
            String tokenKey = CacheConstants.getUserTokenKey(userId);
            TokenInfo oldTokenInfo = redisClient.get(tokenKey, TokenInfo.class);

            // 如果存在旧Token，删除旧Token
            if (oldTokenInfo != null) {
                String oldToken = oldTokenInfo.getToken();
                redisClient.delete(CacheConstants.getTokenUserKey(oldToken));
                log.info("用户重复登录，已删除旧Token: userId={}, deviceId={}", userId, oldTokenInfo.getDeviceId());
            }

            // token详情
            TokenInfo tokenInfo = TokenInfo.builder()
                    .token(token)
                    .deviceId(deviceInfo.getDeviceId())
                    .deviceType(deviceInfo.getDeviceType())
                    .deviceName(deviceInfo.getDeviceName())
                    .loginTime(System.currentTimeMillis())
                    .lastAccessTime(System.currentTimeMillis())
                    .ip(deviceInfo.getIp())
                    .build();

            redisClient.set(tokenKey, tokenInfo, CacheConstants.ExpireTime.TOKEN_EXPIRE);
        }
    }

    @Override
    public boolean validateToken(String token) {
        // 从Redis查询Token是否存在（不检查JWT过期时间，过期时间由Redis TTL控制）
        Long userId = redisClient.get(CacheConstants.getTokenUserKey(token), Long.class);
        return userId != null;
    }

    @Override
    public Long getUserIdByToken(String token) {
        return redisClient.get(CacheConstants.getTokenUserKey(token), Long.class);
    }

    @Override
    public boolean shouldRefreshToken(String token) {
        try {
            // Token的剩余过期时间
            Long expire = redisClient.getExpire(CacheConstants.getTokenUserKey(token));

            // 如果剩余时间小于刷新阈值，则需要续期
            return expire < tokenProperties.getRefreshThreshold();
        } catch (Exception e) {
            log.error("检查Token是否需要续期失败: token={}", token, e);
            return false;
        }
    }

    @Override
    public Boolean checkToken(String token) {
        // 校验Token有效性
        boolean validated = jwtUtil.validateToken(token);
        // 校验Token是否过期
        validated = validated && validateToken(token);
        if (!validated) {
            return false;
        }
        // 验证续期
        if (shouldRefreshToken(token)) {
            refreshToken(token);
            log.debug("Token已续期: token={}", token);
        }
        // 更新Token最后访问时间
        updateLastAccessTime(token);
        return true;
    }

    @Override
    public boolean refreshToken(String token) {
        try {
            Long userId = getUserIdByToken(token);
            if (userId == null) {
                return false;
            }

            // 更新Token过期时间（续期）
            if (TokenProperties.LoginMode.MULTI.equals(tokenProperties.getLoginMode())) {
                // 多设备模式：更新设备信息
                String devicesKey = CacheConstants.getUserDevicesKey(userId);
                Set<String> deviceIds = redisClient.sget(devicesKey, String.class);
                if (deviceIds != null) {
                    for (String deviceId : deviceIds) {
                        DeviceInfo deviceInfo = redisClient.get(CacheConstants.getDeviceKey(userId, deviceId), DeviceInfo.class);
                        if (deviceInfo != null && token.equals(deviceInfo.getToken())) {
                            deviceInfo.setLastAccessTime(System.currentTimeMillis());
                            // 更新设备详情过期时间（续期）
                            redisClient.set(CacheConstants.getDeviceKey(userId, deviceId), deviceInfo, CacheConstants.ExpireTime.TOKEN_EXPIRE);
                            // 更新设备列表过期时间（续期）
                            redisClient.expire(devicesKey, CacheConstants.ExpireTime.TOKEN_EXPIRE);
                            break;
                        }
                    }
                }
            } else {
                // 单设备模式：更新Token信息
                TokenInfo tokenInfo = redisClient.get(CacheConstants.getUserTokenKey(userId), TokenInfo.class);
                if (tokenInfo != null && token.equals(tokenInfo.getToken())) {
                    tokenInfo.setLastAccessTime(System.currentTimeMillis());
                    // 更新Token信息过期时间（续期）
                    redisClient.set(CacheConstants.getUserTokenKey(userId), tokenInfo, CacheConstants.ExpireTime.TOKEN_EXPIRE);
                }
            }

            // 更新反向索引过期时间（续期）
            redisClient.set(CacheConstants.getTokenUserKey(token), userId, CacheConstants.ExpireTime.TOKEN_EXPIRE);

            return true;
        } catch (Exception e) {
            log.error("刷新Token失败: token={}", token, e);
            return false;
        }
    }

    @Override
    public void logout(String token) {
        Long userId = getUserIdByToken(token);
        if (userId == null) {
            return;
        }

        if (TokenProperties.LoginMode.MULTI.equals(tokenProperties.getLoginMode())) {
            // 多设备模式：删除设备信息
            String devicesKey = CacheConstants.getUserDevicesKey(userId);
            Set<String> deviceIds = redisClient.sget(devicesKey, String.class);
            if (deviceIds != null) {
                for (String deviceId : deviceIds) {
                    DeviceInfo deviceInfo = redisClient.get(CacheConstants.getDeviceKey(userId, deviceId), DeviceInfo.class);
                    if (deviceInfo != null && token.equals(deviceInfo.getToken())) {
                        kickDevice(userId, deviceId);
                        break;
                    }
                }
            }
        } else {
            // 单设备模式：删除Token信息
            redisClient.delete(CacheConstants.getUserTokenKey(userId));
        }

        // 删除反向索引
        redisClient.delete(CacheConstants.getTokenUserKey(token));
    }

    @Override
    public void forceLogout(Long userId) {
        if (TokenProperties.LoginMode.MULTI.equals(tokenProperties.getLoginMode())) {
            // 多设备模式：删除所有设备
            String devicesKey = CacheConstants.getUserDevicesKey(userId);
            Set<String> deviceIds = redisClient.sget(devicesKey, String.class);
            if (deviceIds != null) {
                for (String deviceId : deviceIds) {
                    kickDevice(userId, deviceId);
                }
            }
        } else {
            // 单设备模式：删除Token信息
            TokenInfo tokenInfo = redisClient.get(CacheConstants.getUserTokenKey(userId), TokenInfo.class);
            if (tokenInfo != null) {
                redisClient.delete(CacheConstants.getTokenUserKey(tokenInfo.getToken()));
                redisClient.delete(CacheConstants.getUserTokenKey(userId));
            }
        }

        log.info("用户被强制下线: userId={}", userId);
    }

    @Override
    public List<DeviceInfo> getDeviceList(Long userId) {
        if (!TokenProperties.LoginMode.MULTI.equals(tokenProperties.getLoginMode())) {
            // 单设备模式：返回空列表
            return new ArrayList<>();
        }

        String devicesKey = CacheConstants.getUserDevicesKey(userId);
        Set<String> deviceIds = redisClient.sget(devicesKey, String.class);
        if (deviceIds == null || deviceIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<DeviceInfo> devices = new ArrayList<>();
        for (String deviceId : deviceIds) {
            DeviceInfo deviceInfo = redisClient.get(CacheConstants.getDeviceKey(userId, deviceId), DeviceInfo.class);
            if (deviceInfo != null) {
                devices.add(deviceInfo);
            }
        }

        // 按最后访问时间排序（最新的在前）
        devices.sort(Comparator.comparing(DeviceInfo::getLastAccessTime).reversed());

        return devices;
    }

    @Override
    public void kickDevice(Long userId, String deviceId) {
        DeviceInfo deviceInfo = redisClient.get(CacheConstants.getDeviceKey(userId, deviceId), DeviceInfo.class);
        if (deviceInfo == null) {
            return;
        }

        String token = deviceInfo.getToken();

        // 删除Token反向索引
        redisClient.delete(CacheConstants.getTokenUserKey(token));

        // 从设备列表中移除
        String devicesKey = CacheConstants.getUserDevicesKey(userId);
        redisClient.srem(devicesKey, deviceId);

        // 删除设备详情
        redisClient.delete(CacheConstants.getDeviceKey(userId, deviceId));

        log.info("设备已被踢出: userId={}, deviceId={}", userId, deviceId);
    }

    @Override
    public void kickOtherDevices(Long userId, String currentDeviceId) {
        String devicesKey = CacheConstants.getUserDevicesKey(userId);
        Set<String> deviceIds = redisClient.sget(devicesKey, String.class);
        if (deviceIds == null || deviceIds.isEmpty()) {
            return;
        }

        for (String deviceId : deviceIds) {
            if (!deviceId.equals(currentDeviceId)) {
                kickDevice(userId, deviceId);
            }
        }
    }

    @Override
    public void updateLastAccessTime(String token) {
        Long userId = getUserIdByToken(token);
        if (userId == null) {
            return;
        }

        long currentTime = System.currentTimeMillis();

        if (TokenProperties.LoginMode.MULTI.equals(tokenProperties.getLoginMode())) {
            // 多设备模式：更新设备最后访问时间
            String devicesKey = CacheConstants.getUserDevicesKey(userId);
            Set<String> deviceIds = redisClient.sget(devicesKey, String.class);
            if (deviceIds != null) {
                for (String deviceId : deviceIds) {
                    DeviceInfo deviceInfo = redisClient.get(CacheConstants.getDeviceKey(userId, deviceId), DeviceInfo.class);
                    if (deviceInfo != null && token.equals(deviceInfo.getToken())) {
                        deviceInfo.setLastAccessTime(currentTime);
                        redisClient.set(CacheConstants.getDeviceKey(userId, deviceId), deviceInfo, CacheConstants.ExpireTime.TOKEN_EXPIRE);
                        break;
                    }
                }
            }
        } else {
            // 单设备模式：更新Token最后访问时间
            TokenInfo tokenInfo = redisClient.get(CacheConstants.getUserTokenKey(userId), TokenInfo.class);
            if (tokenInfo != null && token.equals(tokenInfo.getToken())) {
                tokenInfo.setLastAccessTime(currentTime);
                redisClient.set(CacheConstants.getUserTokenKey(userId), tokenInfo, CacheConstants.ExpireTime.TOKEN_EXPIRE);
            }
        }
    }

    /**
     * 查找最旧的设备（按最后访问时间）
     *
     * @param userId    用户ID
     * @param deviceIds 设备ID集合
     * @return 最旧的设备ID
     */
    private String findOldestDevice(Long userId, Set<String> deviceIds) {
        String oldestDeviceId = null;
        long oldestTime = Long.MAX_VALUE;

        for (String deviceId : deviceIds) {
            DeviceInfo deviceInfo = redisClient.get(CacheConstants.getDeviceKey(userId, deviceId), DeviceInfo.class);
            if (deviceInfo != null) {
                // 获取最后访问时间，如果为null则使用登录时间，再为null则使用当前时间
                Long lastAccessTime = deviceInfo.getLastAccessTime();
                if (lastAccessTime == null) {
                    lastAccessTime = deviceInfo.getLoginTime();
                }
                if (lastAccessTime == null) {
                    lastAccessTime = System.currentTimeMillis();
                }

                // 找出最旧的设备
                if (lastAccessTime < oldestTime) {
                    oldestTime = lastAccessTime;
                    oldestDeviceId = deviceId;
                }
            }
        }
        return oldestDeviceId;
    }
}

