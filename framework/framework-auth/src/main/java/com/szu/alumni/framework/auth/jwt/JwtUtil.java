package com.szu.alumni.framework.auth.jwt;

import com.szu.alumni.framework.auth.context.UserContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 提供JWT的生成、解析、验证等功能
 * 通过AuthAutoConfiguration自动配置注入
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RequiredArgsConstructor
public class JwtUtil {

    private final JwtProperties jwtProperties;

    /**
     * 生成JWT Token
     * 注意：设置过期时间用于续期判断，但Token的有效性由Redis中的TTL控制
     * JWT的过期时间仅用于判断是否需要续期，实际有效性由Redis TTL决定
     *
     * @param userContext 用户上下文
     * @return Token字符串
     */
    public String generateToken(UserContext userContext) {
        // 准备Claims数据
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userContext.getUserId());
        claims.put("username", userContext.getUsername());
        claims.put("collegeLeaderId", userContext.getCollegeLeaderId());

        // 当前时间
        Date now = new Date();
        // 过期时间（用于续期判断，但实际有效性由Redis TTL控制）
        Date expirationDate = new Date(now.getTime() + jwtProperties.getExpiration());

        // 生成密钥
        SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));

        // 生成Token（设置过期时间用于续期判断，但实际有效性由Redis控制）
        return Jwts.builder()
                .claims(claims)
                .subject(userContext.getUserId().toString())
                .issuedAt(now)
                .expiration(expirationDate)  // 设置过期时间，用于续期判断
                .signWith(key)
                .compact();
    }

    /**
     * 解析JWT Token
     * 注意：不检查过期时间，Token的有效性由Redis中的TTL控制
     *
     * @param token Token字符串
     * @return 用户上下文
     */
    public UserContext parseToken(String token) {
        try {
            // 生成密钥
            SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));

            // 解析Token获取Claims（不验证过期时间）
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .clockSkewSeconds(Long.MAX_VALUE / 1000) // 设置时钟偏移为最大值，避免过期校验
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            // 构建用户上下文
            UserContext userContext = new UserContext();
            userContext.setUserId(claims.get("userId", Long.class));
            userContext.setUsername(claims.get("username", String.class));
            userContext.setCollegeLeaderId(claims.get("collegeLeaderId", Long.class));

            return userContext;
        } catch (Exception e) {
            log.error("解析Token失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 验证Token签名是否有效（不检查过期时间）
     * Token的有效性由Redis中的TTL控制，不依赖JWT的过期时间
     *
     * @param token Token字符串
     * @return true-签名有效，false-签名无效
     */
    public boolean validateToken(String token) {
        try {
            // 生成密钥
            SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));

            // 解析Token（只验证签名，不验证过期时间）
            // 使用clockSkew设置为Long.MAX_VALUE，避免过期时间校验
            Jwts.parser()
                    .verifyWith(key)
                    .clockSkewSeconds(Long.MAX_VALUE / 1000) // 设置时钟偏移为最大值，避免过期校验
                    .build()
                    .parseSignedClaims(token);

            return true;
        } catch (Exception e) {
            log.error("Token签名验证失败：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 从请求头中提取Token
     *
     * @param authHeader 请求头中的Authorization值
     * @return Token字符串
     */
    public String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith(jwtProperties.getTokenPrefix())) {
            // 去除Token前缀
            return authHeader.substring(jwtProperties.getTokenPrefix().length());
        }
        return null;
    }

    /**
     * 获取Token的过期时间
     * 注意：如果Token生成时没有设置过期时间，此方法返回null
     * Token的有效性由Redis中的TTL控制，不依赖JWT的过期时间
     *
     * @param token Token字符串
     * @return 过期时间（时间戳，毫秒），如果Token无效或没有过期时间返回null
     */
    public Long getExpirationTime(String token) {
        try {
            // 生成密钥
            SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));

            // 解析Token获取Claims（不验证过期时间）
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .clockSkewSeconds(Long.MAX_VALUE / 1000) // 设置时钟偏移为最大值，避免过期校验
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            // 获取过期时间（可能为null，因为Token生成时可能没有设置过期时间）
            Date expiration = claims.getExpiration();
            return expiration != null ? expiration.getTime() : null;
        } catch (Exception e) {
            log.error("获取Token过期时间失败：{}", e.getMessage());
            return null;
        }
    }
}

