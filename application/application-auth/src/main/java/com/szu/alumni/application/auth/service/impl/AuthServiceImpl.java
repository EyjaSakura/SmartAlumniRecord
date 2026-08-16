package com.szu.alumni.application.auth.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.szu.alumni.application.auth.service.AuthService;
import com.szu.alumni.application.auth.service.PermissionService;
import com.szu.alumni.component.auth.service.score.ScoreRuntimeService;
import com.szu.alumni.component.auth.service.TokenService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.RedissonLockTemplate;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.constant.SystemConstants;
import com.szu.alumni.component.common.constant.UserTypeConstant;
import com.szu.alumni.component.common.dto.auth.response.LoginResponse;
import com.szu.alumni.component.common.dto.auth.response.PermissionTreeNodeResponse;
import com.szu.alumni.component.common.entity.relation.UserRoleEntity;
import com.szu.alumni.component.common.entity.role.RoleEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.enums.RoleEnum;
import com.szu.alumni.component.common.enums.StatusEnum;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import com.szu.alumni.component.repository.dao.role.RoleDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.component.wx.model.WxJscode2SessionResult;
import com.szu.alumni.component.wx.service.WxService;
import com.szu.alumni.framework.auth.context.UserContext;
import com.szu.alumni.framework.auth.jwt.JwtUtil;
import com.szu.alumni.framework.auth.util.DeviceInfo;
import com.szu.alumni.framework.auth.util.DeviceUtil;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import jodd.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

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

    /**
     * 注册积分规则 actionCode（与积分规则管理配置保持一致）
     */
    private static final String REGISTER_SCORE_ACTION_CODE = "register";

    private final UserDao userDao;
    private final UserRoleDao userRoleDao;
    private final RoleDao roleDao;
    private final JwtUtil jwtUtil;
    private final RedissonLockTemplate redissonLockTemplate;
    private final RBloomFilter<String> userRegisterCachePenetrationBloomFilter;
    private final RedisClient redisClient;
    private final PermissionService permissionService;
    private final WxService wxService;
    private final TokenService tokenService;
    private final ScoreRuntimeService scoreRuntimeService;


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
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(String wxMpCode) {
        AssertUtil.isTrue(StringUtil.isNotBlank(wxMpCode), ResultCode.WX_MP_CODE_NULL);
        WxJscode2SessionResult wxJscode2SessionResult = wxService.jsCode2Session(wxMpCode);
        String openid = wxJscode2SessionResult.getOpenid();
        // 根据openId查询用户
        UserEntity user = userDao.getOneByWxOpenId(openid);
        // 如果用户不存在，则先注册
        if (user == null) {
            log.info("小程序用户不存在，开始自动注册，openid={}", openid);
            // 调用小程序注册方法
            registerByWxOpenId(openid);
            // 注册成功后重新查询用户
            user = userDao.getOneByWxOpenId(openid);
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

        // 查询用户权限树
        List<PermissionTreeNodeResponse> permissionTree = permissionService.getUserPermissionTree(user.getId());

        // 获取用户权限字符串并存到redis
        Set<String> permissionsByPermissionTree = permissionService.getPermissionsByPermissionTree(permissionTree);
        redisClient.set(CacheConstants.getUserPermissionCacheKey(user.getId()), permissionsByPermissionTree, 60 * 60 * 24);

        // 构建用户上下文
        UserContext userContext = UserContext.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .collegeLeaderId(user.getCollegeLeaderId())
                .build();

        // 获取设备对象
        DeviceInfo deviceInfo = DeviceUtil.getDeviceInfo();

        // 检查设备是否登录
        DeviceInfo deviceInfoByCache = redisClient.get(CacheConstants.getDeviceKey(user.getId(), deviceInfo.getDeviceId()), DeviceInfo.class);
        //AssertUtil.isTrue(deviceInfoByCache == null, ResultCode.ALREADY_LOGGED_IN);
        String token;
        if (deviceInfoByCache != null) {
            token = deviceInfoByCache.getToken();
        } else {
            // 生成Token
            token = jwtUtil.generateToken(userContext);
            deviceInfo.setToken(token);

            // 存储Token到Redis（通过TokenService，支持多设备登录）
            tokenService.saveToken(user.getId(), deviceInfo);
        }

        // 构建登录响应
        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .userType(user.getUserType())
                .collegeLeaderId(user.getCollegeLeaderId())
                .permissionTree(permissionTree)
                .build();
    }

    /**
     * Web用户注册
     * 使用分布式锁保证并发安全，使用事务保证数据一致性
     * 
     * @param username 用户名
     * @param password 密码
     * @param nickname 昵称
     * @return 注册结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean register(String username, String password, String nickname, String openId) {
        // 通过布隆过滤器检查用户名是否已存在
        AssertUtil.isFalse(userRegisterCachePenetrationBloomFilter.contains(username), ResultCode.USER_ALREADY_EXISTS);
        
        // 创建用户实体
        UserEntity user = UserEntity.builder()
                .username(username)
                .password(DigestUtil.md5Hex(password))
                .nickname(nickname)
                .wxOpenid(openId)
                .userType(UserTypeConstant.TOURIST.getValue())
                .status(StatusEnum.ENABLE.getCode())
                .build();
        
        // 使用分布式锁模板进行并发控制，防止重复注册
        Boolean success = redissonLockTemplate.tryExecuteWithLock(0L,
                CacheConstants.getUserRegisterLockCacheKey(username),
                () -> saveUserInfo(user));
        
        AssertUtil.isTrue(Boolean.TRUE.equals(success), ResultCode.USER_ALREADY_EXISTS);
        log.info("用户注册成功：username={}", username);

        // 注册成功后直接在业务代码中发放注册积分（不走AOP切面）
        grantRegisterScore(user);

        return Boolean.TRUE;
    }

    /**
     * 保存用户及角色信息
     * 注意：此方法由register方法内部调用，事务由外层register方法控制
     * 
     * @param user 用户实体
     * @return 是否保存成功
     */
    private Boolean saveUserInfo(UserEntity user) {
        // 保存用户
        boolean saveUser = userDao.save(user);

        // 按 role_code 查询普通用户角色，避免硬编码 roleId
        RoleEntity role = roleDao.getOneByRoleCode(RoleEnum.USER.getRoleCode());
        AssertUtil.notNull(role, ResultCode.ROLE_NOT_FOUND);

        // 创建用户角色关联
        UserRoleEntity userRole = UserRoleEntity.builder()
                .userId(user.getId())
                .roleId(role.getId())
                .build();

        // 保存用户角色关联
        boolean saveUserRole = userRoleDao.save(userRole);
        
        // 添加到布隆过滤器
        userRegisterCachePenetrationBloomFilter.add(user.getUsername());
        
        // 返回保存结果
        return saveUser && saveUserRole;
    }

    /**
     * 发放注册积分
     * 说明：注册积分直接在注册流程中调用，不依赖 @ScoreOperation 切面。
     *
     * @param user 注册成功的用户
     */
    private void grantRegisterScore(UserEntity user) {
        try {
            // 根据 actionCode 查询启用状态的注册积分规则
            var registerRule = scoreRuntimeService.getEnabledRule(REGISTER_SCORE_ACTION_CODE);
            if (registerRule == null) {
                log.info("未配置启用的注册积分规则，跳过发放: userId={}", user.getId());
                return;
            }
            // 调用积分运行时服务执行注册积分变更
            scoreRuntimeService.applyScoreChange(user.getId(), registerRule, 0L, "用户注册奖励积分");
        } catch (Exception e) {
            // 积分发放失败不影响注册主流程，只记录错误日志便于排查
            log.error("注册积分发放失败: userId={}, username={}", user.getId(), user.getUsername(), e);
        }
    }


    /**
     * 小程序用户注册
     * 自动生成用户名，密码为空
     * 
     * @param openId 微信小程序登录凭证
     */
    @Transactional(rollbackFor = Exception.class)
    public void registerByWxOpenId(String openId) {
        String password = SystemConstants.DEFAULT_RESET_PASSWORD;
        String nickname = "微信用户";
        register(openId, password, nickname, openId);
    }
}