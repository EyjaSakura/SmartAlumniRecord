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
    ProfileResponse getProfile(Long userId);

    /**
     * 修改个人资料
     * @param request 修改个人资料请求
     * @return 修改成功
     */
    Boolean updateProfile(UpdateProfileRequest request);
}
