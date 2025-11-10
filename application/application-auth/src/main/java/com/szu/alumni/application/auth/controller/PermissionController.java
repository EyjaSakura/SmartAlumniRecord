package com.szu.alumni.application.auth.controller;

import com.szu.alumni.component.auth.service.PermissionService;
import com.szu.alumni.component.common.dto.auth.request.GrantPermissionsRequest;
import com.szu.alumni.component.common.dto.auth.response.PermissionTreeNodeResponse;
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
 * 权限管理控制器
 * 提供权限授权、取消授权、查询权限树等接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/auth/permission")
@RequiredArgsConstructor
@Tag(name = "权限管理", description = "权限管理相关接口")
public class PermissionController {

    private final PermissionService permissionService;

    /**
     * 给角色授权
     * 将指定的权限分配给角色
     *
     * @param request 授权请求
     * @return 是否成功
     */
    @PostMapping("/grant")
    @Operation(summary = "给角色授权", description = "将指定的权限分配给角色")
    public Result<Boolean> grantPermissionsToRole(@Valid @RequestBody GrantPermissionsRequest request) {
        log.info("给角色授权：roleId={}, permissionIds={}", request.getRoleId(), request.getPermissionIds());
        // 调用权限服务进行授权
        Boolean result = permissionService.grantPermissionsToRole(request.getRoleId(), request.getPermissionIds());
        // 返回成功响应
        return Result.success("授权成功", result);
    }

    /**
     * 给角色取消授权
     * 移除角色的指定权限
     *
     * @param request 取消授权请求
     * @return 是否成功
     */
    @PostMapping("/revoke")
    @Operation(summary = "给角色取消授权", description = "移除角色的指定权限")
    public Result<Boolean> revokePermissionsFromRole(@Valid @RequestBody GrantPermissionsRequest request) {
        log.info("给角色取消授权：roleId={}, permissionIds={}", request.getRoleId(), request.getPermissionIds());
        // 调用权限服务取消授权
        Boolean result = permissionService.revokePermissionsFromRole(request.getRoleId(), request.getPermissionIds());
        // 返回成功响应
        return Result.success("取消授权成功", result);
    }

    /**
     * 查询角色权限树
     * 获取角色拥有的所有权限，以树形结构返回
     *
     * @param roleId 角色ID
     * @return 权限树节点列表
     */
    @GetMapping("/role/{roleId}")
    @Operation(summary = "查询角色权限树", description = "获取角色拥有的所有权限，以树形结构返回")
    public Result<List<PermissionTreeNodeResponse>> getRolePermissionTree(
            @Parameter(description = "角色ID", required = true, example = "1")
            @PathVariable("roleId") Long roleId) {
        log.info("查询角色权限树：roleId={}", roleId);
        // 调用权限服务查询权限树
        List<PermissionTreeNodeResponse> permissionTree = permissionService.getRolePermissionTree(roleId);
        // 返回成功响应
        return Result.success(permissionTree);
    }

    /**
     * 查询用户权限树
     * 获取用户所有角色拥有的权限，以树形结构返回
     *
     * @param userId 用户ID
     * @return 权限树节点列表
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "查询用户权限树", description = "获取用户所有角色拥有的权限，以树形结构返回")
    public Result<List<PermissionTreeNodeResponse>> getUserPermissionTree(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable("userId") Long userId) {
        log.info("查询用户权限树：userId={}", userId);
        // 调用权限服务查询权限树
        List<PermissionTreeNodeResponse> permissionTree = permissionService.getUserPermissionTree(userId);
        // 返回成功响应
        return Result.success(permissionTree);
    }
}

