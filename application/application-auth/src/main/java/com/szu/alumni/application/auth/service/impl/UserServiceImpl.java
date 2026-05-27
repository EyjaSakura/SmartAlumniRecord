package com.szu.alumni.application.auth.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.auth.service.UserService;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.common.constant.SystemConstants;
import com.szu.alumni.component.common.constant.UserTypeConstant;
import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import com.szu.alumni.component.common.dto.location.response.MyLocationResponse;
import com.szu.alumni.component.common.dto.user.request.CreatePublishPostUserRequest;
import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.dto.user.response.NoAdminUserPageResponse;
import com.szu.alumni.component.common.dto.user.response.PublishPostUserInfoResponse;
import com.szu.alumni.component.common.dto.user.response.UserInfoResponse;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.feign.client.community.LocationClient;
import com.szu.alumni.component.feign.client.manager.AlumniClient;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.base.exception.BaseException;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户信息服务实现类
 * 提供用户-信息管理相关的业务逻辑
 *
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final UserAlumniDao userAlumniDao;
    private final AlumniClient alumniClient;
    private final LocationClient locationClient;


    /**
     * 获取用户分页信息 不含管理员
     * 返回基本信息 + 校友档案信息
     * @param request 请求参数
     * @return 分页结果
     */
    @Override
    public PageResult<NoAdminUserPageResponse> getNoAdminUserPages(UserPagesRequest request) {
        // 调用 UserDao 的分页查询方法
        Page<UserEntity> page = userDao.selectNoAdminUserPages(request);

        // 收集本次用户id列表 查询对应的校友档案信息id
        List<Long> userIdList = page.getRecords().stream().map(UserEntity::getId).toList();
        Map<Long, List<Long>> userIdToAlumniIdsMap = userAlumniDao.selectUserIdToAlumniIdsMap(userIdList);

        // 收集所有需要的校友档案ID
        List<Long> allAlumniIds = userIdToAlumniIdsMap.values().stream()
                .flatMap(List::stream)
                .distinct()
                .toList();


        // 通过Feign调用获取校友档案详细信息
        List<AlumniPageResponse> alumniListByIds = new ArrayList<>();
        if (!allAlumniIds.isEmpty()) {
            alumniListByIds = alumniClient.getAlumniListByIds(allAlumniIds).getData();
        }


        // 构建校友档案ID到详细信息的映射
        Map<Long, AlumniPageResponse> alumniIdToInfoMap;
        if (alumniListByIds != null && !alumniListByIds.isEmpty()) {
            alumniIdToInfoMap = alumniListByIds.stream()
                    .collect(Collectors.toMap(AlumniPageResponse::getId, Function.identity()));
        } else {
            alumniIdToInfoMap = Collections.emptyMap();
        }

        // 构造返回结果
        List<NoAdminUserPageResponse> noAdminUserPageResponseList = page.getRecords().stream()
                .map(userEntity -> {
                    Long userId = userEntity.getId();
                    List<Long> alumniIds = userIdToAlumniIdsMap.getOrDefault(userId, new ArrayList<>());
                    List<AlumniPageResponse> alumniInfos = alumniIds.stream()
                            .map(alumniIdToInfoMap::get)
                            .filter(Objects::nonNull)
                            .toList();
                    return NoAdminUserPageResponse.builder()
                            .id(userId)
                            .username(userEntity.getUsername())
                            .realName(userEntity.getRealName())
                            .gender(userEntity.getGender())
                            .avatar(userEntity.getAvatar())
                            .userType(userEntity.getUserType())
                            .email(userEntity.getEmail())
                            .phone(userEntity.getPhone())
                            .companyName(userEntity.getCompanyName())
                            .status(userEntity.getStatus())
                            .alumniInfos(alumniInfos)
                            .build();
                })
                .collect(Collectors.toList());
        return new PageResult<NoAdminUserPageResponse>(noAdminUserPageResponseList, page.getTotal(), page.getCurrent(), page.getSize());

    }

    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    @Override
    public UserInfoResponse getUserInfoById(Long userId) {
        UserEntity user = userDao.getById(userId);
        AssertUtil.notNull(user, "用户不存在");
        return entityToUserInfoResponse(user);
    }

    /**
     * 改变用户 启用禁用状态
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    @Override
    @Log(module = "用户管理", action = "改变用户状态", description = "改变用户状态")
    public Boolean changeUserStatus(Long userId,Integer status) {
        return userDao.changeUserStatus(userId,status);
    }

    /**
     * 获取所有发布帖子的用户
     *
     * @return 用户列表
     */
    @Override
    public List<PublishPostUserInfoResponse> getPublishPostUser() {
        List<UserEntity> users = userDao.getListByUserType(UserTypeConstant.BACKGROUND_POST_USER.getValue());
        return users.stream().map(user -> PublishPostUserInfoResponse.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build()).toList();
    }

    /**
     * 创建后台发帖用户
     *
     * @param request 创建请求
     * @return 创建的用户信息
     */
    @Override
    @Log(module = "用户管理", action = "创建后台发帖用户", description = "创建后台发帖用户")
    public PublishPostUserInfoResponse createPublishPostUser(CreatePublishPostUserRequest request) {
        // 默认密码
        String defaultPassword = SystemConstants.DEFAULT_RESET_PASSWORD;
        String encodedPassword = DigestUtil.bcrypt(defaultPassword);
        
        // 生成随机用户名
        String username = "post_user_" + System.currentTimeMillis();
        
        // 构建用户实体
        UserEntity user = UserEntity.builder()
                .username(username)
                .password(encodedPassword)
                .nickname(request.getNickname())
                .avatar(request.getAvatar())
                .bio(request.getBio())
                .userType(UserTypeConstant.BACKGROUND_POST_USER.getValue())
                .status(1)
                .gender(0)
                .build();
        
        // 保存用户
        boolean saved = userDao.save(user);
        AssertUtil.isTrue(saved, "用户创建失败");
        
        log.info("创建后台发帖用户成功：{}", username);
        
        // 返回用户信息
        return PublishPostUserInfoResponse.builder()
                .id(user.getId())
                .nickname(request.getNickname())
                .avatar(request.getAvatar())
                .build();
    }

    /**
     * 用户实体转用户信息响应
     * @param user 用户实体
     * @return 用户信息响应
     */
    public UserInfoResponse entityToUserInfoResponse(UserEntity user) {
        // 查询地理位置信息（带容错处理）
        MyLocationResponse myLocation = new MyLocationResponse();
        try {
            var result = locationClient.getMyLocation();
            if (result != null && result.isSuccess()) {
                myLocation = result.getData();
            } else {
                log.warn("获取地理位置信息失败，userId: {}, 原因：{}", user.getId(),
                        result != null ? result.getMessage() : "unknown error");
            }
        } catch (BaseException e) {
            log.error("地理位置服务不可用，userId: {}, 错误：{}", user.getId(), e.getMessage(), e);
        } catch (Exception e) {
            log.error("获取地理位置信息异常，userId: {}", user.getId(), e.getMessage(), e);
        }
        return UserInfoResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .wxOpenid(user.getWxOpenid())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .phone(user.getPhone())
                .gender(user.getGender())
                .realName(user.getRealName())
                .userType(user.getUserType())
                .companyName(user.getCompanyName())
                .jobTitle(user.getJobTitle())
                .industry(user.getIndustry())
                .locationResponse(myLocation)
                .bio(user.getBio())
                .birthday(user.getBirthday())
                .qq(user.getQq())
                .wechat(user.getWechat())
                .collegeLeaderId(user.getCollegeLeaderId())
                .build();
    }


}
