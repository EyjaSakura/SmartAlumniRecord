package com.szu.alumni.application.auth.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.szu.alumni.application.auth.service.AuthService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.RedissonLockTemplate;
import com.szu.alumni.component.common.dto.auth.request.LoginRequest;
import com.szu.alumni.component.common.dto.auth.response.LoginResponse;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.enums.StatusEnum;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.auth.context.UserContext;
import com.szu.alumni.framework.auth.jwt.JwtUtil;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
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
public class AuthServiceImpl implements AuthService {

    private final UserDao userDao;
    private final JwtUtil jwtUtil;
    private final RedissonLockTemplate redissonLockTemplate;
    private final RBloomFilter<String> userRegisterCachePenetrationBloomFilter;

    public LoginResponse login(LoginRequest loginRequest) {
        // 查询用户
        UserEntity user = userDao.getOneByUsernamePassword(loginRequest.getUsername(), DigestUtil.md5Hex(loginRequest.getPassword()));
        // 验证用户是否存在
        AssertUtil.notNull(user, ResultCode.USERNAME_OR_PASSWORD_MISTAKE);
        // 验证用户状态是否启用
        AssertUtil.isTrue(StatusEnum.ENABLE.getCode().equals(user.getStatus()), ResultCode.USER_NOT_ENABLE);
        // 构建用户上下文
        UserContext userContext = UserContext.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .roles(user.getRoles())
                .build();
        // 生成Token
        String token = jwtUtil.generateToken(userContext);
        // 构建登录响应
        LoginResponse loginResponse = LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build();
        log.info("用户登录成功：{}", user.getUsername());
        return loginResponse;
    }

    public Boolean register(String username, String password, String nickname) {
        // 通过布隆过滤器检查用户名是否已存在
        AssertUtil.isFalse(userRegisterCachePenetrationBloomFilter.contains(username), ResultCode.USER_ALREADY_EXISTS);
        // 创建用户实体
        UserEntity user = UserEntity.builder()
                .username(username)
                .password(DigestUtil.md5Hex(password))
                .nickname(nickname)
                .status(StatusEnum.ENABLE.getCode())
                .roles("USER")
                .build();
        // 使用分布式锁模板进行并发控制
        Boolean success = redissonLockTemplate.tryExecuteWithLock(0L,
                CacheConstants.getUserRegisterLockCacheKey(username),
                () -> {
                    boolean save = userDao.save(user);
                    userRegisterCachePenetrationBloomFilter.add(username);
                    return save;
                });
        AssertUtil.isTrue(Boolean.TRUE.equals(success), ResultCode.USER_ALREADY_EXISTS);
        log.info("用户注册成功：{}", username);
        return Boolean.TRUE;
    }
}