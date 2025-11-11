package com.szu.alumni.application.auth.controller;

import com.szu.alumni.component.auth.annotation.RequirePermission;
import com.szu.alumni.component.auth.service.PermissionService;
import com.szu.alumni.component.auth.service.UserRoleService;
import com.szu.alumni.component.common.dto.auth.response.PermissionTreeNodeResponse;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.dto.user.request.AssignRolesRequest;
import com.szu.alumni.component.common.dto.user.request.RemoveRolesRequest;
import com.szu.alumni.component.common.dto.user.request.UpdateUserRolesRequest;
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

    // ========================= 用户-角色关联管理接口 =========================

    /**
     * 给用户分配角色
     * 添加用户的角色（不会删除原有角色）
     *
     * @param request 分配角色请求
     * @return 是否成功
     */
    @PostMapping("/role/assign")
    @Operation(summary = "分配用户角色", description = "[user:assign] 添加用户的角色，不会删除原有角色")
    @RequirePermission("user:assign")
    public Result<Boolean> assignRolesToUser(@Valid @RequestBody AssignRolesRequest request) {
        log.info("给用户分配角色：userId={}, roleIds={}", request.getUserId(), request.getRoleIds());
        // 调用用户角色服务分配角色
        Boolean result = userRoleService.assignRoles(request);
        // 返回成功响应
        return Result.success("分配角色成功", result);
    }

    /**
     * 移除用户角色
     * 移除用户的指定角色
     *
     * @param request 移除角色请求
     * @return 是否成功
     */
    @PostMapping("/role/remove")
    @Operation(summary = "移除用户角色", description = "[user:remove] 移除用户的指定角色")
    @RequirePermission("user:remove")
    public Result<Boolean> removeRolesFromUser(@Valid @RequestBody RemoveRolesRequest request) {
        log.info("移除用户角色：userId={}, roleIds={}", request.getUserId(), request.getRoleIds());
        // 调用用户角色服务移除角色
        Boolean result = userRoleService.removeRoles(request);
        // 返回成功响应
        return Result.success("移除角色成功", result);
    }

    /**
     * 更新用户角色（覆盖式更新）
     * 先清空用户现有角色，再分配新角色
     *
     * @param userId 用户ID
     * @param request 更新用户角色请求
     * @return 是否成功
     */
    @PutMapping("/{userId}/roles")
    @Operation(summary = "更新用户角色", description = "[user:update-roles] 覆盖式更新用户角色，会先清空现有角色")
    @RequirePermission("user:update-roles")
    public Result<Boolean> updateUserRoles(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable("userId") Long userId,
            @Valid @RequestBody UpdateUserRolesRequest request) {
        log.info("更新用户角色：userId={}, roleIds={}", userId, request.getRoleIds());
        // 调用用户角色服务更新角色
        Boolean result = userRoleService.updateUserRoles(userId, request);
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
}

