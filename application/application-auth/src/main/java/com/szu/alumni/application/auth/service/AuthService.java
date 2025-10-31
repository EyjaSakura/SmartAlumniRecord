package com.szu.alumni.application.auth.service;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.szu.alumni.application.auth.dto.LoginRequest;
import com.szu.alumni.application.auth.dto.LoginResponse;
import com.szu.alumni.component.common.enums.StatusEnum;
import com.szu.alumni.component.repository.entity.UserEntity;
import com.szu.alumni.component.repository.mapper.UserMapper;
import com.szu.alumni.framework.auth.context.UserContext;
import com.szu.alumni.framework.auth.jwt.JwtUtil;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现类
 * 提供登录、注册等认证相关的业务逻辑
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    public LoginResponse login(LoginRequest loginRequest) {
        // 根据用户名查询用户
        LambdaQueryWrapper<UserEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserEntity::getUsername, loginRequest.getUsername());
        UserEntity user = userMapper.selectOne(queryWrapper);

        // 验证用户是否存在
        AssertUtil.notNull(user, ResultCode.USER_NOT_FOUND);

        // 验证密码是否正确（使用MD5加密）
        String encryptedPassword = DigestUtil.md5Hex(loginRequest.getPassword());
        AssertUtil.equals(user.getPassword(), encryptedPassword, "密码错误");

        // 验证用户状态是否启用
        AssertUtil.equals(user.getStatus(), StatusEnum.ENABLE.getCode(), "用户已被禁用");

        // 构建用户上下文
        UserContext userContext = new UserContext();
        userContext.setUserId(user.getId());
        userContext.setUsername(user.getUsername());
        userContext.setNickname(user.getNickname());
        userContext.setRoles(user.getRoles());

        // 生成Token
        String token = jwtUtil.generateToken(userContext);

        // 构建登录响应
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(token);
        loginResponse.setUserId(user.getId());
        loginResponse.setUsername(user.getUsername());
        loginResponse.setNickname(user.getNickname());
        loginResponse.setAvatar(user.getAvatar());

        log.info("用户登录成功：{}", user.getUsername());
        return loginResponse;
    }

    /**
     * 用户注册
     *
     * @param username 用户名
     * @param password 密码
     * @param nickname 昵称
     * @return 是否注册成功
     */
    public Boolean register(String username, String password, String nickname) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<UserEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserEntity::getUsername, username);
        Long count = userMapper.selectCount(queryWrapper);
        AssertUtil.isTrue(count == 0, ResultCode.USER_ALREADY_EXISTS);

        // 创建用户实体
        UserEntity user = new UserEntity();
        user.setUsername(username);
        // 密码使用MD5加密
        user.setPassword(DigestUtil.md5Hex(password));
        user.setNickname(nickname);
        user.setStatus(StatusEnum.ENABLE.getCode());
        user.setRoles("USER");

        // 插入数据库
        int result = userMapper.insert(user);

        log.info("用户注册成功：{}", username);
        return result > 0;
    }
}

