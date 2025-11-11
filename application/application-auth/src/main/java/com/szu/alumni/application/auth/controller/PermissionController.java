package com.szu.alumni.application.auth.controller;

import com.szu.alumni.component.auth.service.PermissionService;
import com.szu.alumni.component.common.dto.auth.request.GrantPermissionsRequest;
import com.szu.alumni.component.common.dto.auth.response.PermissionTreeNodeResponse;
import com.szu.alumni.component.common.dto.permission.request.CreatePermissionRequest;
import com.szu.alumni.component.common.dto.permission.request.PermissionQueryRequest;
import com.szu.alumni.component.common.dto.permission.request.UpdatePermissionRequest;
import com.szu.alumni.component.common.dto.permission.response.PermissionResponse;
import com.szu.alumni.component.common.vo.PageResult;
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

    // ========================= CRUD接口 =========================

    /**
     * 创建权限
     * 添加新的权限到系统中
     *
     * @param request 创建权限请求
     * @return 权限响应
     */
    @PostMapping
    @Operation(summary = "创建权限", description = "添加新的权限到系统中")
    public Result<PermissionResponse> createPermission(@Valid @RequestBody CreatePermissionRequest request) {
        log.info("创建权限：permissionCode={}, permissionName={}", request.getPermissionCode(), request.getPermissionName());
        // 调用权限服务创建权限
        PermissionResponse response = permissionService.createPermission(request);
        // 返回成功响应
        return Result.success("创建权限成功", response);
    }

    /**
     * 更新权限
     * 修改已有权限的信息
     *
     * @param request 更新权限请求
     * @return 权限响应
     */
    @PutMapping
    @Operation(summary = "更新权限", description = "修改已有权限的信息")
    public Result<PermissionResponse> updatePermission(@Valid @RequestBody UpdatePermissionRequest request) {
        log.info("更新权限：permissionId={}, permissionCode={}", request.getId(), request.getPermissionCode());
        // 调用权限服务更新权限
        PermissionResponse response = permissionService.updatePermission(request);
        // 返回成功响应
        return Result.success("更新权限成功", response);
    }

    /**
     * 删除权限
     * 删除指定ID的权限，会同时删除其所有子权限
     *
     * @param permissionId 权限ID
     * @return 是否成功
     */
    @DeleteMapping("/{permissionId}")
    @Operation(summary = "删除权限", description = "删除指定ID的权限，会同时删除其所有子权限")
    public Result<Boolean> deletePermission(
            @Parameter(description = "权限ID", required = true, example = "1")
            @PathVariable("permissionId") Long permissionId) {
        log.info("删除权限：permissionId={}", permissionId);
        // 调用权限服务删除权限
        Boolean result = permissionService.deletePermission(permissionId);
        // 返回成功响应
        return Result.success("删除权限成功", result);
    }

    /**
     * 根据ID查询权限详情
     * 获取指定ID的权限详细信息
     *
     * @param permissionId 权限ID
     * @return 权限响应
     */
    @GetMapping("/{permissionId}")
    @Operation(summary = "查询权限详情", description = "获取指定ID的权限详细信息")
    public Result<PermissionResponse> getPermissionById(
            @Parameter(description = "权限ID", required = true, example = "1")
            @PathVariable("permissionId") Long permissionId) {
        log.info("查询权限详情：permissionId={}", permissionId);
        // 调用权限服务查询权限
        PermissionResponse response = permissionService.getPermissionById(permissionId);
        // 返回成功响应
        return Result.success(response);
    }

    /**
     * 分页查询权限列表
     * 根据条件分页查询权限列表
     *
     * @param request 查询请求
     * @return 分页结果
     */
    @PostMapping("/query")
    @Operation(summary = "分页查询权限列表", description = "根据条件分页查询权限列表")
    public Result<PageResult<PermissionResponse>> queryPermissions(@RequestBody PermissionQueryRequest request) {
        log.info("分页查询权限列表：current={}, size={}", request.getCurrent(), request.getSize());
        // 调用权限服务查询权限列表
        PageResult<PermissionResponse> result = permissionService.queryPermissions(request);
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 查询所有权限列表（不分页）
     * 获取所有权限，不分页
     *
     * @return 权限列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询所有权限列表", description = "获取所有权限，不分页")
    public Result<List<PermissionResponse>> listAllPermissions() {
        log.info("查询所有权限列表");
        // 调用权限服务查询所有权限
        List<PermissionResponse> result = permissionService.listAllPermissions();
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 查询所有权限树（包含所有权限）
     * 获取所有权限的树形结构，不论状态
     *
     * @return 权限树节点列表
     */
    @GetMapping("/tree/all")
    @Operation(summary = "查询所有权限树", description = "获取所有权限的树形结构，不论状态")
    public Result<List<PermissionTreeNodeResponse>> getAllPermissionTree() {
        log.info("查询所有权限树");
        // 调用权限服务查询所有权限树
        List<PermissionTreeNodeResponse> result = permissionService.getAllPermissionTree();
        // 返回成功响应
        return Result.success(result);
    }
}

