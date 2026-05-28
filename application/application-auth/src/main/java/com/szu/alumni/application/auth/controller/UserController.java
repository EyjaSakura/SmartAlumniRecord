package com.szu.alumni.application.auth.controller;

import com.szu.alumni.application.auth.service.UserService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.application.auth.service.PermissionService;
import com.szu.alumni.application.auth.service.UserRoleService;
import com.szu.alumni.component.common.dto.auth.response.PermissionTreeNodeResponse;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.dto.user.request.CreatePublishPostUserRequest;
import com.szu.alumni.component.common.dto.user.request.UpdateUserRolesRequest;
import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.dto.user.response.PublishPostUserInfoResponse;
import com.szu.alumni.component.common.dto.user.response.UserInfoResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.user.response.NoAdminUserPageResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 * 提供用户-角色关联管理等接口
 * 提供用户-校友信息管理接口
 * 提供用户信息管理接口
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/auth/user")
@RequiredArgsConstructor
@RequirePermission("user")
@Tag(name = "用户管理", description = "用户管理相关接口")
public class UserController {

    private final UserRoleService userRoleService;
    private final PermissionService permissionService;
    private final UserService userService;


    /**
     * 更新用户角色（覆盖式更新）
     * 先清空用户现有角色，再分配新角色
     *
     * @param request 更新用户角色请求
     * @return 是否成功
     */
    @PutMapping("/update/roles")
    @Operation(summary = "更新用户角色", description = "[user:update-roles] 覆盖式更新用户角色，会先清空现有角色")
    @RequirePermission("user:update-roles")
    public Result<Boolean> updateUserRoles(@Valid @RequestBody UpdateUserRolesRequest request) {
        log.info("更新用户角色：userId={}, roleIds={}", request.getUserId(), request.getRoleIds());
        // 调用用户角色服务更新角色
        Boolean result = userRoleService.updateUserRoles(request);
        // 返回成功响应
        return Result.success("更新角色成功", result);
    }

    /**
     * 查询用户角色列表
     * 获取用户拥有的所有角色
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    @GetMapping("/{userId}/roles")
    @Operation(summary = "查询用户角色", description = "[user:roles] 获取用户拥有的所有角色")
    @RequirePermission("user:roles")
    public Result<List<RoleResponse>> getUserRoles(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable("userId") Long userId) {
        log.info("查询用户角色列表：userId={}", userId);
        // 调用用户角色服务查询角色
        List<RoleResponse> result = userRoleService.getUserRoles(userId);
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 查询用户权限树
     * 获取用户所有角色拥有的权限，以树形结构返回
     *
     * @param userId 用户ID
     * @return 权限树节点列表
     */
    @GetMapping("/{userId}/permissions")
    @Operation(summary = "查询用户权限", description = "[user:permissions] 获取用户所有角色拥有的权限，以树形结构返回")
    @RequirePermission("user:permissions")
    public Result<List<PermissionTreeNodeResponse>> getUserPermissions(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable("userId") Long userId) {
        log.info("查询用户权限树：userId={}", userId);
        // 调用权限服务查询权限树
        List<PermissionTreeNodeResponse> permissionTree = permissionService.getUserPermissionTree(userId);
        // 返回成功响应
        return Result.success(permissionTree);
    }

    /**
     * 获取用户分页信息 不含管理员
     * 返回基本信息 + 校友档案信息
     * @param request 请求参数
     * @return 分页结果
     */
    @PostMapping("pages")
    @Operation(summary = "获取用户分页", description = "[user:page] 获取用户分页")
    @RequirePermission("user:page")
    public Result<PageResult<NoAdminUserPageResponse>> getNoAdminUserPages(@RequestBody UserPagesRequest request){
        return Result.success(userService.getNoAdminUserPages(request));
    }

    @PutMapping("/status/{userId}/{status}")
    @Operation(summary = "改变用户状态", description = "[user:change-status] 改变用户状态")
    @RequirePermission("user:change-status")
    public Result<Boolean> changeUserStatus(@PathVariable Long userId,@PathVariable Integer status){
        return Result.success(userService.changeUserStatus(userId,status));
    }

    /**
     * 获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/{userId}")
    @Operation(summary = "获取用户信息", description = "获取用户信息")
    @RequirePermission("user:info")
    public Result<UserInfoResponse> getUserById(@PathVariable Long userId){
        return Result.success(userService.getUserInfoById(userId));
    }

    /**
     * 创建后台发帖用户
     * 
     * @param request 创建请求
     * @return 操作结果
     */
    @PostMapping("/publish-post")
    @Operation(summary = "创建后台发帖用户", description = "创建后台发帖用户")
    @RequirePermission("user:publish-post")
    public Result<PublishPostUserInfoResponse> createPublishPostUser(@RequestBody CreatePublishPostUserRequest request){
        return Result.success(userService.createPublishPostUser(request));
    }

    /**
     * 获取后台发帖用户
     */
    @GetMapping("/publish-post")
    @Operation(summary = "获取后台发帖用户", description = "获取后台发帖用户")
    @RequirePermission("user:publish-post")
    public Result<List<PublishPostUserInfoResponse>> getPublishPostUser(){
        return Result.success(userService.getPublishPostUser());
    }


}

