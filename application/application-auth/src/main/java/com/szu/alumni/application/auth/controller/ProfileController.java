package com.szu.alumni.application.auth.controller;

import com.szu.alumni.application.auth.service.ProfileService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.profile.request.UpdateProfileRequest;
import com.szu.alumni.component.common.dto.profile.response.ProfileResponse;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 个人资料管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth/profile")
@RequiredArgsConstructor
@RequirePermission("profile")
@Tag(name = "个人资料管理", description = "个人资料管理")
public class ProfileController {

    private final ProfileService profileService;

    /**
     * 获取个人资料
     * 用户资料 + 校友信息
     * @return 个人资料
     */
    @RequestMapping("")
    public Result<ProfileResponse> getProfile() {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        return Result.success(profileService.getProfile(userId));
    }

    /**
     * 修改个人资料
     * @param request 修改个人资料请求
     * @return 修改成功
     */
    @PostMapping
    public Result<Boolean> updateProfile(@RequestBody UpdateProfileRequest request){
        return Result.success(profileService.updateProfile(request));
    }
}
