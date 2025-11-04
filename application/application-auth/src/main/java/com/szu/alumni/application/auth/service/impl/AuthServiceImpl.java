package com.szu.alumni.application.auth.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.szu.alumni.application.auth.service.AuthService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.RedissonLockTemplate;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.auth.response.LoginResponse;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.enums.StatusEnum;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.auth.context.UserContext;
import com.szu.alumni.framework.auth.jwt.JwtUtil;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import jodd.util.StringUtil;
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
    private final RedisClient redisClient;


    /**
     * Web用户登录
     * 
     * @param username 用户名
     * @param password 密码
     * @return 登录响应
     */
    @Override
    public LoginResponse login(String username, String password) {
        AssertUtil.isTrue(StringUtil.isNotBlank(username) || StringUtil.isNotBlank(password), ResultCode.USERNAME_OR_PASSWORD_NULL);
        // TODO :检查用户名格式，密码的复杂程度
        // 查询用户
        UserEntity user = userDao.getOneByUsernamePassword(username, DigestUtil.md5Hex(password));
        return getTokenByUserEntity(user);
    }

    /**
     * 小程序用户登录
     *
     * @param wxMpCode 微信小程序登录凭证
     * @return 登录响应
     */
    @Override
    public LoginResponse login(String wxMpCode) {
        AssertUtil.isTrue(StringUtil.isNotBlank(wxMpCode), ResultCode.WX_MP_CODE_NULL);
        // 根据wxMpCode查询用户
        UserEntity user = userDao.getOneByWxMpCode(wxMpCode);
        // 如果用户不存在，则先注册
        if (user == null) {
            log.info("小程序用户不存在，开始自动注册，wxMpCode={}", wxMpCode);
            // 调用小程序注册方法
            registerByWxMpCode(wxMpCode);
            // 注册成功后重新查询用户
            user = userDao.getOneByWxMpCode(wxMpCode);
            AssertUtil.notNull(user, ResultCode.USER_NOT_FOUND);
        }
        return getTokenByUserEntity(user);
    }

    /**
     * 根据用户实体生成Token并返回登录响应
     * 同时将Token和用户上下文存储到Redis中，供网关使用
     * 
     * @param user 用户实体
     * @return 登录响应
     */
    private LoginResponse getTokenByUserEntity(UserEntity user) {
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
        
        // 将Token和用户上下文存储到Redis中（key: token, value: UserContext）
        // 设置过期时间为7天（与JWT的过期时间保持一致）
        redisClient.set(token, userContext, 7 * 24 * 60 * 60L);
        log.info("用户登录成功，Token已存储到Redis：username={}, token={}", user.getUsername(), token);
        
        // 构建登录响应
        LoginResponse loginResponse = LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build();
        
        return loginResponse;
    }


    /**
     * Web用户注册
     * 
     * @param username 用户名
     * @param password 密码
     * @param nickname 昵称
     * @return 注册结果
     */
    @Override
    public Boolean register(String username, String password, String nickname, String wxMpCode) {
        // 通过布隆过滤器检查用户名是否已存在
        AssertUtil.isFalse(userRegisterCachePenetrationBloomFilter.contains(username), ResultCode.USER_ALREADY_EXISTS);
        // 创建用户实体
        UserEntity user = UserEntity.builder()
                .username(username)
                .password(DigestUtil.md5Hex(password))
                .nickname(nickname)
                .wxMpCode(wxMpCode)
                .status(StatusEnum.ENABLE.getCode())
                .roles("USER")
                .build();
        // 使用分布式锁模板进行并发控制
        Boolean success = redissonLockTemplate.tryExecuteWithLock(0L,
                CacheConstants.getUserRegisterLockCacheKey(username),
                () -> {
                    boolean save = userDao.save(user);
                    // 添加到布隆过滤器
                    userRegisterCachePenetrationBloomFilter.add(username);
                    return save;
                });
        AssertUtil.isTrue(Boolean.TRUE.equals(success), ResultCode.USER_ALREADY_EXISTS);
        log.info("用户注册成功：{}", username);
        return Boolean.TRUE;
    }

    /**
     * 小程序用户注册
     * 自动生成用户名，密码为空
     * 
     * @param wxMpCode 微信小程序登录凭证
     */
    private void registerByWxMpCode(String wxMpCode) {
        // 生成唯一的用户名（使用UUID的简化形式）
        String password = "123456";
        String nickname = "微信用户_" + IdUtil.simpleUUID().substring(0, 8);
        register(wxMpCode, password, nickname, wxMpCode);
    }
}