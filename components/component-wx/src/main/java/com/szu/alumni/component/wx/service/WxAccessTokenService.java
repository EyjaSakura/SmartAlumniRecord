package com.szu.alumni.component.wx.service;

import cn.hutool.http.HttpUtil;
import com.szu.alumni.component.wx.properties.WxProperties;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 微信 Access Token 服务
 * 负责获取和管理微信接口调用凭证（Access Token）
 * 使用稳定版接口（getStableAccessToken），有效期 7200 秒
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxAccessTokenService {

    private final WxProperties wxProperties;
    private final StringRedisTemplate redisTemplate;

    /**
     * 稳定版 access_token 获取接口地址
     */
    private static final String STABLE_ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/stable_token";

    /**
     * Redis 中存储 access_token 的 key
     */
    private static final String ACCESS_TOKEN_REDIS_KEY = "wx:access_token";

    /**
     * access_token 有效期（秒）
     * 稳定版接口返回的有效期为 7200 秒
     */
    private static final int ACCESS_TOKEN_EXPIRE_SECONDS = 7200;

    /**
     * Redis 中 access_token 的过期时间（秒）
     * 设置为 7100 秒，比实际有效期提前 100 秒过期，确保不会出现 token 失效的情况
     */
    private static final int REDIS_EXPIRE_SECONDS = 7100;

    /**
     * 获取微信 access_token（带缓存）
     * 优先从 Redis 缓存中获取，如果缓存不存在或已过期，则调用微信接口获取
     *
     * @return access_token
     */
    public String getAccessToken() {
        // 1. 尝试从 Redis 获取
        String cachedToken = getCachedAccessToken();
        if (cachedToken != null && !cachedToken.isEmpty()) {
            log.debug("从 Redis 缓存中获取 access_token");
            return cachedToken;
        }

        // 2. Redis 中没有，调用微信接口获取
        log.info("Redis 缓存中未找到 access_token，调用微信接口获取");
        return fetchAccessTokenFromWeChat();
    }

    /**
     * 强制刷新 access_token
     * 忽略缓存，直接从微信接口获取新的 access_token
     * 注意：强制刷新模式每天限用 20 次且需间隔 30 秒，慎用！
     *
     * @return 新的 access_token
     */
    public String refreshAccessToken() {
        log.info("强制刷新 access_token");
        return fetchAccessTokenFromWeChat();
    }

    /**
     * 从 Redis 缓存中获取 access_token
     *
     * @return access_token，如果缓存不存在则返回 null
     */
    private String getCachedAccessToken() {
        try {
            return redisTemplate.opsForValue().get(ACCESS_TOKEN_REDIS_KEY);
        } catch (Exception e) {
            log.error("从 Redis 获取 access_token 失败：{}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 调用微信接口获取 access_token
     * 使用稳定版接口（getStableAccessToken）
     *
     * @return access_token
     */
    private String fetchAccessTokenFromWeChat() {
        // 构建请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("grant_type", "client_credential");
        requestBody.put("appid", wxProperties.getAppid());
        requestBody.put("secret", wxProperties.getSecret());
        // force_refresh 默认为 false，使用普通模式

        try {
            // 发送 POST 请求
            String response = HttpUtil.post(STABLE_ACCESS_TOKEN_URL, JsonUtil.toJson(requestBody));
            
            // 记录响应结果
            log.debug("微信接口响应：{}", response);

            // 解析响应结果
            Map<String, Object> result = JsonUtil.fromJson(response, Map.class);
            
            // 检查解析结果是否为 null
            if (result == null) {
                log.error("获取 access_token 失败：响应解析结果为 null，原始响应：{}", response);
                throw new BusinessException("获取 access_token 失败：响应解析异常");
            }

            // 检查是否返回错误码
            if (result.containsKey("errcode")) {
                Integer errcode = (Integer) result.get("errcode");
                String errmsg = (String) result.get("errmsg");
                log.error("获取 access_token 失败：errcode={}, errmsg={}", errcode, errmsg);
                throw new BusinessException("获取 access_token 失败：" + errmsg);
            }

            // 获取 access_token
            String accessToken = (String) result.get("access_token");
            Integer expiresIn = (Integer) result.get("expires_in");

            if (accessToken == null || accessToken.isEmpty()) {
                log.error("获取 access_token 失败：返回数据中未找到 access_token，完整响应：{}", result);
                throw new BusinessException("获取 access_token 失败：返回数据异常");
            }

            // 存储到 Redis
            saveAccessTokenToRedis(accessToken, expiresIn != null ? expiresIn : ACCESS_TOKEN_EXPIRE_SECONDS);

            log.info("获取 access_token 成功，有效期：{}秒", expiresIn != null ? expiresIn : ACCESS_TOKEN_EXPIRE_SECONDS);
            return accessToken;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取 access_token 异常：{}", e.getMessage(), e);
            throw new BusinessException("获取 access_token 异常：" + e.getMessage());
        }
    }

    /**
     * 将 access_token 保存到 Redis 缓存
     *
     * @param accessToken access_token
     * @param expiresIn   有效期（秒）
     */
    private void saveAccessTokenToRedis(String accessToken, int expiresIn) {
        try {
            // 计算 Redis 过期时间，比实际有效期提前 100 秒
            int redisExpireTime = Math.min(expiresIn - 100, REDIS_EXPIRE_SECONDS);
            if (redisExpireTime < 60) {
                redisExpireTime = 60; // 至少保留 60 秒
            }

            redisTemplate.opsForValue().set(ACCESS_TOKEN_REDIS_KEY, accessToken, redisExpireTime, TimeUnit.SECONDS);
            log.debug("access_token 已保存到 Redis，Redis 过期时间：{}秒", redisExpireTime);
        } catch (Exception e) {
            log.error("保存 access_token 到 Redis 失败：{}", e.getMessage(), e);
            // Redis 保存失败不影响返回 token，只是下次需要重新获取
        }
    }

    /**
     * 删除缓存的 access_token
     * 用于在 access_token 失效时手动清除缓存
     */
    public void clearAccessToken() {
        try {
            redisTemplate.delete(ACCESS_TOKEN_REDIS_KEY);
            log.info("已清除 Redis 中的 access_token 缓存");
        } catch (Exception e) {
            log.error("清除 access_token 缓存失败：{}", e.getMessage(), e);
        }
    }

    /**
     * 检查 access_token 是否有效
     *
     * @return true=有效，false=无效或不存在
     */
    public boolean isAccessTokenValid() {
        String cachedToken = getCachedAccessToken();
        return cachedToken != null && !cachedToken.isEmpty();
    }
}
