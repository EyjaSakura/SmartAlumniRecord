package com.szu.alumni.application.auth.controller;

import cn.hutool.core.util.StrUtil;
import com.szu.alumni.application.auth.service.AuthService;
import com.szu.alumni.component.auth.service.TokenService;
import com.szu.alumni.component.common.dto.auth.request.LoginRequest;
import com.szu.alumni.component.common.dto.auth.request.RegisterRequest;
import com.szu.alumni.component.common.dto.auth.response.LoginResponse;
import com.szu.alumni.component.feign.client.agent.EmbeddingClient;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.auth.jwt.JwtUtil;
import com.szu.alumni.framework.base.response.Result;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 提供登录、注册等认证相关接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;
    private final JwtUtil jwtUtil;
    @Lazy
    @Resource
    private EmbeddingClient embeddingClient;


    /**
     * 用户登录接口（Web和小程序双端登录）
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("用户登录请求：username={}", loginRequest.getUsername());
        // 调用认证服务进行登录
        LoginResponse loginResponse = StrUtil.isNotBlank(loginRequest.getWxMpCode()) ?
                authService.login(loginRequest.getWxMpCode()) :
                authService.login(loginRequest.getUsername(), loginRequest.getPassword());
        // 返回成功响应
        return Result.success(loginResponse);
    }

    /**
     * 用户注册接口
     *
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<Boolean> register(@Valid @RequestBody RegisterRequest registerRequest) {
        log.info("用户注册请求：username={}", registerRequest.getUsername());
        // 调用认证服务进行注册
        Boolean result = authService.register(registerRequest.getUsername(), registerRequest.getPassword(), registerRequest.getNickname(), null);
        // 返回成功响应
        return Result.success("注册成功", result);
    }

    /**
     * 用户登出接口
     *
     * @param request HTTP请求
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Result<Boolean> logout(HttpServletRequest request) {
        // 从请求头中提取Token
        String authHeader = request.getHeader("Authorization");
        String token = jwtUtil.extractToken(authHeader);

        if (token != null) {
            // 调用TokenService删除Token
            tokenService.logout(token);
            log.info("用户登出成功: userId={}", UserContextHolder.getUserId());
        }

        return Result.success("登出成功", true);
    }

    /**
     * 测试接口
     *
     * @return 测试消息
     */
    @GetMapping("/test")
    public Result<String> test() {
        Long userId = UserContextHolder.getUserId();
        embeddingClient.addEmbedding("test");
        return Result.success("认证服务正常运行！");
    }
}

