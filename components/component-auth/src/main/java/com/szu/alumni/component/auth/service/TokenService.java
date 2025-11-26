package com.szu.alumni.component.auth.service;

import com.szu.alumni.framework.auth.util.DeviceInfo;

import java.util.List;

/**
 * Token管理服务接口
 * 提供Token的存储、验证、刷新、设备管理等功能
 *
 * @author SmartAlumniRecord
 */
public interface TokenService {

    /**
     * 存储Token（多设备模式）
     *
     * @param userId    用户ID
     *  @param deviceInfo   设备信息
     */
    void saveToken(Long userId, DeviceInfo deviceInfo);

    /**
     * 验证Token是否有效（只检查Redis中是否存在，不检查JWT过期时间）
     *
     * @param token Token字符串
     * @return 是否有效
     */
    boolean validateToken(String token);

    /**
     * 从Token获取用户ID
     *
     * @param token Token字符串
     * @return 用户ID，如果Token无效返回null
     */
    Long getUserIdByToken(String token);

    /**
     * 刷新Token（续期）
     *
     * @param token 当前Token
     * @return 是否刷新成功
     */
    boolean refreshToken(String token);

    /**
     * 退出登录（删除Token）
     *
     * @param token Token字符串
     */
    void logout(String token);

    /**
     * 强制下线（删除用户所有Token）
     *
     * @param userId 用户ID
     */
    void forceLogout(Long userId);

    /**
     * 获取设备列表
     *
     * @param userId 用户ID
     * @return 设备列表
     */
    List<DeviceInfo> getDeviceList(Long userId);

    /**
     * 踢出指定设备
     *
     * @param userId   用户ID
     * @param deviceId 设备ID
     */
    void kickDevice(Long userId, String deviceId);

    /**
     * 踢出其他所有设备（保留当前设备）
     *
     * @param userId         用户ID
     * @param currentDeviceId 当前设备ID
     */
    void kickOtherDevices(Long userId, String currentDeviceId);

    /**
     * 更新最后访问时间
     *
     * @param token Token字符串
     */
    void updateLastAccessTime(String token);

    /**
     * 检查Token是否需要续期
     * 根据JWT Token的过期时间和配置的刷新阈值判断
     *
     * @param token Token字符串
     * @return 是否需要续期
     */
    boolean shouldRefreshToken(String token);

    /**
     * 检查Token有效性
     * @param token
     * @return
     */
    Boolean checkToken(String token);
}

