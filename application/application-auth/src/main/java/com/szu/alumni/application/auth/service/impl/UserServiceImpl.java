package com.szu.alumni.application.auth.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.auth.service.UserService;
import com.szu.alumni.component.common.constant.SystemConstants;
import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.dto.user.response.NoAdminUserPageResponse;
import com.szu.alumni.component.common.dto.user.response.UserInfoResponse;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.feign.client.manager.AlumniClient;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import com.szu.alumni.component.repository.dao.role.RoleDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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

        log.info("allAlumniIds: {}", allAlumniIds);
        // 通过Feign调用获取校友档案详细信息
        List<AlumniPageResponse> alumniListByIds = new ArrayList<>();
        if (!allAlumniIds.isEmpty()) {
            alumniListByIds = alumniClient.getAlumniListByIds(allAlumniIds).getData();
        }
        log.info("alumniListByIds: {}", alumniListByIds);

        // 构建校友档案ID到详细信息的映射
        Map<Long, AlumniPageResponse> alumniIdToInfoMap = alumniListByIds.stream()
                .collect(Collectors.toMap(AlumniPageResponse::getId, Function.identity()));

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
     * 用户实体转用户信息响应
     * @param user 用户实体
     * @return 用户信息响应
     */
    public UserInfoResponse entityToUserInfoResponse(UserEntity user) {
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
                .province(user.getProvince())
                .city(user.getCity())
                .district(user.getDistrict())
                .address(user.getAddress())
                .longitude(user.getLongitude())
                .latitude(user.getLatitude())
                .bio(user.getBio())
                .birthday(user.getBirthday())
                .qq(user.getQq())
                .wechat(user.getWechat())
                .collegeLeaderId(user.getCollegeLeaderId())
                .build();
    }


}
