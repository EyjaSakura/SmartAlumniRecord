package com.szu.alumni.application.auth.service;

import com.szu.alumni.component.common.dto.auth.request.LoginRequest;
import com.szu.alumni.component.common.dto.auth.response.LoginResponse;

/**
 * 认证服务接口
 */
public interface AuthService {
    /**
     * 用户登录
     * @param loginRequest
     * @return
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 用户注册
     * @param username
     * @param password
     * @param nickname
     * @return
     */
    Boolean register(String username, String password, String nickname);
}
