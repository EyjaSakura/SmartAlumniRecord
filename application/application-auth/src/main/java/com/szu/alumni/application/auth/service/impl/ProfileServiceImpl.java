package com.szu.alumni.application.auth.service.impl;

import com.szu.alumni.application.auth.service.ProfileService;
import com.szu.alumni.application.auth.service.UserService;
import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import com.szu.alumni.component.common.dto.profile.request.UpdateProfileRequest;
import com.szu.alumni.component.common.dto.profile.response.ProfileResponse;
import com.szu.alumni.component.common.dto.user.response.UserInfoResponse;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.feign.client.manager.AlumniClient;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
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


    /**
     * 获取个人资料
     * 用户资料 + 校友信息
     * @return 个人资料
     */
    @Override
    public ProfileResponse getProfileByUserId(Long userId) {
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
        UserEntity user = userDao.getById(request.getId());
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
                .province(request.getProvince())
                .city(request.getCity())
                .district(request.getDistrict())
                .address(request.getAddress())
                .longitude(request.getLongitude())
                .latitude(request.getLatitude())
                .bio(request.getBio())
                .birthday(request.getBirthday())
                .qq(request.getQq())
                .wechat(request.getWechat())
                .build();
        user.setId(request.getId());
        return userDao.updateById(user);
    }
}
