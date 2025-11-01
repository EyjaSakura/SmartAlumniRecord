package com.szu.alumni.application.auth.controller;

import com.szu.alumni.application.auth.service.AuthService;
import com.szu.alumni.component.common.dto.auth.request.LoginRequest;
import com.szu.alumni.component.common.dto.auth.response.LoginResponse;
import com.szu.alumni.application.auth.service.impl.AuthServiceImpl;
import com.szu.alumni.framework.base.response.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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


    /**
     * 用户登录接口
     * 互斥登录
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("用户登录请求：username={}", loginRequest.getUsername());
        // 调用认证服务进行登录
        LoginResponse loginResponse = authService.login(loginRequest);
        // 返回成功响应
        return Result.success(loginResponse);
    }

    /**
     * 用户注册接口
     *
     * @param username 用户名
     * @param password 密码
     * @param nickname 昵称
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<Boolean> register(@RequestParam String username,
                                     @RequestParam String password,
                                     @RequestParam String nickname) {
        log.info("用户注册请求：username={}", username);
        // 调用认证服务进行注册
        Boolean result = authService.register(username, password, nickname);
        // 返回成功响应
        return Result.success("注册成功", result);
    }

    /**
     * 测试接口
     *
     * @return 测试消息
     */
    @GetMapping("/test")
    public Result<String> test() {
        return Result.success("认证服务正常运行！");
    }
}

