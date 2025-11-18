package com.szu.alumni.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.szu.alumni.component.auth.service.TokenService;
import com.szu.alumni.component.common.constant.SystemConstants;
import com.szu.alumni.framework.auth.constant.AuthHeaderConstants;
import com.szu.alumni.framework.auth.context.UserContext;
import com.szu.alumni.framework.auth.jwt.JwtUtil;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.gateway.config.AuthWhiteListProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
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

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final AuthWhiteListProperties whiteListProperties;
    private final TokenService tokenService;
    
    /**
     * 路径匹配器，支持通配符匹配
     * 例如：/api/auth/** 可以匹配 /api/auth/login、/api/auth/register 等
     */
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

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
        String token = jwtUtil.extractToken(authHeader);

        // 1. 验证Token格式和签名（JWT验证）
        if (!jwtUtil.validateToken(token)) {
            log.warn("Token验证失败：{}", token);
            // 拦截请求，返回401未授权
            return unauthorizedResponse(exchange);
        }

        // 2. 从Redis查询Token是否存在（Token有效性由Redis TTL控制）
        if (!tokenService.validateToken(token)) {
            log.warn("Token不存在于Redis：{}", token);
            // 拦截请求，返回401未授权
            return unauthorizedResponse(exchange);
        }

        // 3. 检查Token是否需要续期（根据JWT过期时间和配置的刷新阈值）
        if (tokenService.shouldRefreshToken(token)) {
            tokenService.refreshToken(token);
            log.debug("Token已续期: token={}", token);
        }

        // 4. 更新最后访问时间
        tokenService.updateLastAccessTime(token);

        // 5. 解析Token获取用户信息
        UserContext userContext = jwtUtil.parseToken(token);

        // 将用户信息添加到请求头，传递给下游服务
        ServerHttpRequest modifiedRequest = request.mutate()
                .header(AuthHeaderConstants.HEADER_USER_ID, String.valueOf(userContext.getUserId()))
                .header(AuthHeaderConstants.HEADER_USERNAME, userContext.getUsername())
                .header(AuthHeaderConstants.HEADER_COLLEGE_LEADER_ID, String.valueOf(userContext.getCollegeLeaderId()))
                .build();
        
        log.debug("用户认证成功，用户信息已添加到请求头：userId={}, username={}", 
                userContext.getUserId(), userContext.getUsername());
        
        // 继续执行后续过滤器
        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    /**
     * 判断是否为白名单路径
     * 从Nacos配置中心读取白名单配置
     * 支持通配符匹配，例如：/api/auth/** 可以匹配所有认证相关接口
     * 
     * @param path 请求路径
     * @return 是否为白名单
     */
    private boolean isWhiteList(String path) {
        // 检查是否启用白名单
        if (!whiteListProperties.getEnabled()) {
            return false;
        }
        
        // 遍历白名单路径，使用AntPathMatcher进行匹配
        for (String pattern : whiteListProperties.getPaths()) {
            if (pathMatcher.match(pattern, path)) {
                log.debug("路径 {} 匹配白名单规则: {}", path, pattern);
                return true;
            }
        }
        
        return false;
    }

    /**
     * 返回未授权响应
     * 
     * @param exchange ServerWebExchange
     * @return Mono<Void>
     */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        // 设置响应状态码为401
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        // 设置响应头
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        // 构建统一的错误响应格式
        Result<Void> result = Result.fail(ResultCode.UNAUTHORIZED.getCode(), "Token已过期或无效，请重新登录");
        
        try {
            // 将结果对象转换为JSON字符串
            byte[] bytes = objectMapper.writeValueAsBytes(result);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("序列化错误响应失败", e);
            return response.setComplete();
        }
    }

    @Override
    public int getOrder() {
        // 设置过滤器的优先级，数值越小优先级越高
        // 认证过滤器应该在其他过滤器之前执行
        return -100;
    }
}

