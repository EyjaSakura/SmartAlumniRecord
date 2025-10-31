package com.szu.alumni.framework.auth.jwt;

import cn.hutool.core.date.DateUtil;
import com.szu.alumni.framework.auth.context.UserContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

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
     *
     * @param userContext 用户上下文
     * @return Token字符串
     */
    public String generateToken(UserContext userContext) {
        // 准备Claims数据
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userContext.getUserId());
        claims.put("username", userContext.getUsername());
        claims.put("nickname", userContext.getNickname());
        claims.put("roles", userContext.getRoles());
        claims.put("permissions", userContext.getPermissions());

        // 当前时间
        Date now = new Date();
        // 过期时间
        Date expirationDate = DateUtil.offsetMillisecond(now, jwtProperties.getExpiration().intValue());

        // 生成密钥
        SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));

        // 生成Token
        return Jwts.builder()
                .claims(claims)
                .subject(userContext.getUserId().toString())
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(key)
                .compact();
    }

    /**
     * 解析JWT Token
     *
     * @param token Token字符串
     * @return 用户上下文
     */
    public UserContext parseToken(String token) {
        try {
            // 生成密钥
            SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));

            // 解析Token获取Claims
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            // 构建用户上下文
            UserContext userContext = new UserContext();
            userContext.setUserId(claims.get("userId", Long.class));
            userContext.setUsername(claims.get("username", String.class));
            userContext.setNickname(claims.get("nickname", String.class));
            userContext.setRoles(claims.get("roles", String.class));
            userContext.setPermissions(claims.get("permissions", String.class));

            return userContext;
        } catch (Exception e) {
            log.error("解析Token失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 验证Token是否有效
     *
     * @param token Token字符串
     * @return true-有效，false-无效
     */
    public boolean validateToken(String token) {
        try {
            // 生成密钥
            SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));

            // 解析Token（会自动验证签名和过期时间）
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);

            return true;
        } catch (Exception e) {
            log.error("Token验证失败：{}", e.getMessage());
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
}

