package com.szu.alumni.gateway.filter;

import cn.hutool.core.util.StrUtil;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.constant.SystemConstants;
import com.szu.alumni.framework.auth.context.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 认证全局过滤器
 * 功能：
 * 1. 从请求头中提取Token
 * 2. 从Redis中获取用户上下文信息
 * 3. 将用户信息添加到请求头，传递给下游服务
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticationGlobalFilter implements GlobalFilter, Ordered {

    private final RedisClient redisClient;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        
        // 白名单：登录、注册等接口不需要认证
        if (isWhiteList(path)) {
            log.debug("白名单路径，跳过认证：{}", path);
            return chain.filter(exchange);
        }
        
        // 从请求头中获取Token
        String authHeader = request.getHeaders().getFirst(SystemConstants.TOKEN_HEADER);
        if (StrUtil.isBlank(authHeader)) {
            log.warn("请求头中未找到Token：{}", path);
            return chain.filter(exchange);
        }
        
        // 提取Token（去除 "Bearer " 前缀）
        String token = extractToken(authHeader);
        if (StrUtil.isBlank(token)) {
            log.warn("Token格式不正确：{}", authHeader);
            return chain.filter(exchange);
        }
        
        // 从Redis中获取用户上下文
        UserContext userContext = redisClient.get(token, UserContext.class);
        if (userContext == null) {
            log.warn("Token无效或已过期：{}", token);
            return chain.filter(exchange);
        }
        
        // 将用户信息添加到请求头，传递给下游服务
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Id", String.valueOf(userContext.getUserId()))
                .header("X-Username", userContext.getUsername())
                .header("X-Nickname", userContext.getNickname())
                .header("X-Roles", userContext.getRoles())
                .build();
        
        log.debug("用户认证成功，用户信息已添加到请求头：userId={}, username={}", 
                userContext.getUserId(), userContext.getUsername());
        
        // 继续执行后续过滤器
        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    /**
     * 判断是否为白名单路径
     * 
     * @param path 请求路径
     * @return 是否为白名单
     */
    private boolean isWhiteList(String path) {
        // 登录、注册等接口不需要认证
        return path.startsWith("/auth/login") 
                || path.startsWith("/auth/register")
                || path.startsWith("/auth/test");
    }

    /**
     * 从Authorization请求头中提取Token
     * 
     * @param authHeader Authorization请求头的值
     * @return Token字符串
     */
    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith(SystemConstants.TOKEN_PREFIX)) {
            // 去除 "Bearer " 前缀
            return authHeader.substring(SystemConstants.TOKEN_PREFIX.length());
        }
        return null;
    }

    @Override
    public int getOrder() {
        // 设置过滤器的优先级，数值越小优先级越高
        // 认证过滤器应该在其他过滤器之前执行
        return -100;
    }
}

