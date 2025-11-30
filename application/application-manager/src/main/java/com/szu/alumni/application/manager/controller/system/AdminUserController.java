package com.szu.alumni.application.manager.controller.system;

import com.szu.alumni.application.manager.service.system.AdminUserService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.user.request.AdminUserPagesRequest;
import com.szu.alumni.component.common.dto.user.request.AdminUserUpdateRequest;
import com.szu.alumni.component.common.dto.user.request.CreateCollegeAdminRequest;
import com.szu.alumni.component.common.dto.user.response.AdminUserDetailsResponse;
import com.szu.alumni.component.common.dto.user.response.AdminUserPageResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员管理控制器
 * 提供管理员用户管理接口
 * @Author : Zys
 * @create 2025/11/28 13:09
 */
@Slf4j
@RestController
@RequestMapping("/manager/admin-user")
@RequiredArgsConstructor
@RequirePermission("admin-user")
@Tag(name = "管理员管理", description = "管理员用户管理接口")
public class AdminUserController {

    private final AdminUserService adminUserService;

    /**
     * 获取管理员用户分页
     * @param request 管理员用户分页请求
     * @return 管理员用户分页结果
     */
    @PostMapping("/page")
    @Operation(summary = "获取管理员用户分页", description = "[admin-user:page] 获取管理员用户分页")
    @RequirePermission("admin-user:page")
    public Result<PageResult<AdminUserPageResponse>> getAdminUserPages(@RequestBody AdminUserPagesRequest request) {
        return Result.success(adminUserService.getAdminUserPages(request));
    }
    /**
     * 获取管理员用户详情
     * @param userId 用户ID
     * @return 管理员用户详情
     */
    @GetMapping("/{userId}/details")
    @Operation(summary = "获取管理员用户详情", description = "[admin-user:details] 获取管理员用户详情")
    @RequirePermission("admin-user:details")
    public Result<AdminUserDetailsResponse> getAdminUserDetails(@PathVariable Long userId) {
        return Result.success(adminUserService.getAdminUserDetails(userId));
    }

    /**
     * 更新管理员用户
     * @param request 更新管理员用户请求
     * @return 是否成功
     */
    @PutMapping()
    @Operation(summary = "更新管理员用户", description = "[admin-user:update] 更新管理员用户")
    @RequirePermission("admin-user:update")
    public Result<Boolean> updateAdminUser(@RequestBody AdminUserUpdateRequest request) {
        return Result.status(adminUserService.updateAdminUser(request));
    }

    /**
     * 重置管理员用户密码
     * @param userId 用户ID
     * @return 是否成功
     */
    @PutMapping("/{userId}/resetPassword")
    @Operation(summary = "重置管理员用户密码", description = "[admin-user:reset-password] 重置管理员用户密码")
    @RequirePermission("admin-user:reset-password")
    public Result<Boolean> resetPassword(@PathVariable Long userId){
        return Result.status(adminUserService.resetPassword(userId));
    }

    /**
     * 创建学院管理员
     * @param request 请求
     * @return 是否成功
     */
    @PostMapping("/college")
    @Operation(summary = "创建学院管理员", description = "创建学院管理员")
    @RequirePermission("admin-user:create-college-admin")
    public Result<Boolean> createCollegeAdmin(@RequestBody CreateCollegeAdminRequest request){
        return Result.status(adminUserService.createCollegeAdmin(request));
    }


}
