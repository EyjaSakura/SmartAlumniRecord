package com.szu.alumni.application.auth.service.impl;

import com.szu.alumni.application.auth.service.ProfileService;
import com.szu.alumni.application.auth.service.UserService;
import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import com.szu.alumni.component.common.dto.company.request.CreateCompanyInfoRequest;
import com.szu.alumni.component.common.dto.location.response.AlumniLocationResponse;
import com.szu.alumni.component.common.dto.profile.request.UpdateProfileRequest;
import com.szu.alumni.component.common.dto.profile.response.ProfileResponse;
import com.szu.alumni.component.common.dto.user.response.UserInfoResponse;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.feign.client.community.CompanyInfoClient;
import com.szu.alumni.component.feign.client.community.LocationClient;
import com.szu.alumni.component.feign.client.manager.AlumniClient;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:22
 */
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserDao userDao;
    private final UserAlumniDao userAlumniDao;
    private final UserService userService;
    private final AlumniClient alumniClient;
    private final LocationClient locationClient;
    private final CompanyInfoClient companyInfoClient;


    /**
     * 获取个人资料
     * 用户资料 + 校友信息
     * @return 个人资料
     */
    @Override
    public ProfileResponse getProfile(Long userId) {
        UserInfoResponse userInfo = userService.getUserInfoById(userId);
        // 获取校友档案id
        List<Long> alumniIds = userAlumniDao.selectAlumniIdsByUserId(userId);

        List<AlumniPageResponse> alumniList = new ArrayList<>();
        if (alumniIds != null && !alumniIds.isEmpty()){
            alumniList = alumniClient.getAlumniListByIds(alumniIds).getData();
        }

        return ProfileResponse.builder()
                .userInfo(userInfo)
                .alumniInfos(alumniList)
                .build();
    }


    @Override
    public Boolean updateProfile(UpdateProfileRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        UserEntity user = userDao.getById(userId);
        AssertUtil.notNull(user, ResultCode.USER_NOT_FOUND);
        user = UserEntity.builder()
                .nickname(request.getNickname())
                .avatar(request.getAvatar())
                .email(request.getEmail())
                .phone(request.getPhone())
                .gender(request.getGender())
                .realName(request.getRealName())
                .companyName(request.getCompanyName())
                .jobTitle(request.getJobTitle())
                .industry(request.getIndustry())
                .bio(request.getBio())
                .birthday(request.getBirthday())
                .qq(request.getQq())
                .wechat(request.getWechat())
                .build();
        user.setId(userId);
        boolean userSave = userDao.updateById(user);
        AssertUtil.isTrue(userSave, "更新用户信息失败");
        if(request.getLocationUpdateRequest() != null){
            Result<Void> response = locationClient.updateLocation(request.getLocationUpdateRequest());
            AssertUtil.isTrue(response.isSuccess(), response.getMessage());
        }
        // 添加公司信息
        if (request.getCompanyName() != null){
            companyInfoClient.addCompanyInfo(new CreateCompanyInfoRequest(request.getCompanyName()));
        }
        return true;
    }
}
