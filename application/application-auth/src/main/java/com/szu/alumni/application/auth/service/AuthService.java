package com.szu.alumni.application.auth.service;

import com.szu.alumni.component.common.dto.auth.response.LoginResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * Web用户登录
     * 
     * @param username 用户名
     * @param password 密码
     * @return 登录响应
     */
    LoginResponse login(String username, String password);

    /**
     * 小程序用户登录
     *
     * @param wxMpCode 微信小程序登录凭证
     * @return 登录响应
     */
    LoginResponse login(String wxMpCode);

    /**
     * 用户注册
     * 
     * @param username 用户名
     * @param password 密码
     * @param nickname 昵称
     * @return 注册结果
     */
    Boolean register(String username, String password, String nickname, String wxMpCode);
}
