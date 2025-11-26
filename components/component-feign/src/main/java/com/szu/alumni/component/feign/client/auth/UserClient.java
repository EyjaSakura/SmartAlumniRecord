package com.szu.alumni.component.feign.client.auth;

import com.szu.alumni.component.common.dto.user.request.CreateCollegeAdminRequest;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 用户服务客户端
 * 用于调用auth服务的用户相关接口
 * 
 * @author SmartAlumniRecord
 */
@FeignClient(
    name = "alumni-auth",
    path = "/auth/user",
    contextId = "userClient"
)
public interface UserClient {

    /**
     * 根据用户ID获取用户信息
     * 
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/{userId}")
    Result<UserEntity> getUserById(@PathVariable("userId") Long userId);

    /**
     * 创建学院管理员
     * @param request 请求
     * @return 是否成功
     */
    @PostMapping("/college-admin")
    Result<Boolean> createCollegeAdmin(@RequestBody CreateCollegeAdminRequest request);

}

