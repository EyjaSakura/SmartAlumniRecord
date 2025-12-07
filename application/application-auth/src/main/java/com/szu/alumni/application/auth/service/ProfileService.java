package com.szu.alumni.application.auth.service;

import com.szu.alumni.component.common.dto.profile.request.UpdateProfileRequest;
import com.szu.alumni.component.common.dto.profile.response.ProfileResponse;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:22
 */
public interface ProfileService {
    /**
     * 获取个人资料
     * 用户资料 + 校友信息
     * @return 个人资料
     */
    ProfileResponse getProfileByUserId(Long userId);

    Boolean updateProfile(UpdateProfileRequest request);
}
