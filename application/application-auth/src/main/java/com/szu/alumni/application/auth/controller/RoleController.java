package com.szu.alumni.application.auth.controller;

import com.szu.alumni.component.auth.annotation.RequirePermission;
import com.szu.alumni.component.auth.service.PermissionService;
import com.szu.alumni.component.auth.service.RoleService;
import com.szu.alumni.component.common.dto.auth.request.GrantPermissionsRequest;
import com.szu.alumni.component.common.dto.auth.response.PermissionTreeNodeResponse;
import com.szu.alumni.component.common.dto.role.request.CreateRoleRequest;
import com.szu.alumni.component.common.dto.role.request.RoleQueryRequest;
import com.szu.alumni.component.common.dto.role.request.UpdateRoleRequest;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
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
 * 角色管理控制器
 * 提供角色CRUD、角色-权限关联管理等接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/auth/role")
@RequiredArgsConstructor
@RequirePermission("role")
@Tag(name = "角色管理", description = "角色管理相关接口")
public class RoleController {

    private final RoleService roleService;
    private final PermissionService permissionService;

    // ========================= 角色CRUD接口 =========================

    /**
     * 创建角色
     * 添加新的角色到系统中
     *
     * @param request 创建角色请求
     * @return 角色响应
     */
    @PostMapping
    @Operation(summary = "创建角色", description = "[role:create] 添加新的角色到系统中")
    @RequirePermission("role:create")
    public Result<RoleResponse> createRole(@Valid @RequestBody CreateRoleRequest request) {
        log.info("创建角色：roleCode={}, roleName={}", request.getRoleCode(), request.getRoleName());
        // 调用角色服务创建角色
        RoleResponse response = roleService.createRole(request);
        // 返回成功响应
        return Result.success("创建角色成功", response);
    }

    /**
     * 更新角色
     * 修改已有角色的信息
     *
     * @param request 更新角色请求
     * @return 角色响应
     */
    @PutMapping
    @Operation(summary = "更新角色", description = "[role:update] 修改已有角色的信息")
    @RequirePermission("role:update")
    public Result<RoleResponse> updateRole(@Valid @RequestBody UpdateRoleRequest request) {
        log.info("更新角色：roleId={}, roleCode={}", request.getId(), request.getRoleCode());
        // 调用角色服务更新角色
        RoleResponse response = roleService.updateRole(request);
        // 返回成功响应
        return Result.success("更新角色成功", response);
    }

    /**
     * 删除角色
     * 删除指定ID的角色
     *
     * @param roleId 角色ID
     * @return 是否成功
     */
    @DeleteMapping("/{roleId}")
    @Operation(summary = "删除角色", description = "[role:delete] 删除指定ID的角色")
    @RequirePermission("role:delete")
    public Result<Boolean> deleteRole(
            @Parameter(description = "角色ID", required = true, example = "1")
            @PathVariable("roleId") Long roleId) {
        log.info("删除角色：roleId={}", roleId);
        // 调用角色服务删除角色
        Boolean result = roleService.deleteRole(roleId);
        // 返回成功响应
        return Result.success("删除角色成功", result);
    }

    /**
     * 根据ID查询角色详情
     * 获取指定ID的角色详细信息
     *
     * @param roleId 角色ID
     * @return 角色响应
     */
    @GetMapping("/{roleId}")
    @Operation(summary = "查询角色详情", description = "[role:view] 获取指定ID的角色详细信息")
    @RequirePermission("role:view")
    public Result<RoleResponse> getRoleById(
            @Parameter(description = "角色ID", required = true, example = "1")
            @PathVariable("roleId") Long roleId) {
        log.info("查询角色详情：roleId={}", roleId);
        // 调用角色服务查询角色
        RoleResponse response = roleService.getRoleById(roleId);
        // 返回成功响应
        return Result.success(response);
    }

    /**
     * 分页查询角色列表
     * 根据条件分页查询角色列表
     *
     * @param request 查询请求
     * @return 分页结果
     */
    @PostMapping("/query")
    @Operation(summary = "分页查询角色", description = "[role:query] 根据条件分页查询角色列表")
    @RequirePermission("role:query")
    public Result<PageResult<RoleResponse>> queryRoles(@RequestBody RoleQueryRequest request) {
        log.info("分页查询角色列表：current={}, size={}", request.getCurrent(), request.getSize());
        // 调用角色服务查询角色列表
        PageResult<RoleResponse> result = roleService.queryRoles(request);
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 查询所有角色列表（不分页）
     * 获取所有角色，不分页
     *
     * @return 角色列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询所有角色", description = "[role:list] 获取所有角色，不分页")
    @RequirePermission("role:list")
    public Result<List<RoleResponse>> listAllRoles() {
        log.info("查询所有角色列表");
        // 调用角色服务查询所有角色
        List<RoleResponse> result = roleService.listAllRoles();
        // 返回成功响应
        return Result.success(result);
    }

    // ========================= 角色-权限关联管理接口 =========================

    /**
     * 给角色授权
     * 将指定的权限分配给角色
     *
     * @param request 授权请求
     * @return 是否成功
     */
    @PostMapping("/permission/grant")
    @Operation(summary = "角色授权", description = "[role:grant] 将指定的权限分配给角色")
    @RequirePermission("role:grant")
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
    @PostMapping("/permission/revoke")
    @Operation(summary = "角色取消授权", description = "[role:revoke] 移除角色的指定权限")
    @RequirePermission("role:revoke")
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
    @GetMapping("/{roleId}/permissions")
    @Operation(summary = "查询角色权限", description = "[role:permissions] 获取角色拥有的所有权限，以树形结构返回")
    @RequirePermission("role:permissions")
    public Result<List<PermissionTreeNodeResponse>> getRolePermissions(
            @Parameter(description = "角色ID", required = true, example = "1")
            @PathVariable("roleId") Long roleId) {
        log.info("查询角色权限树：roleId={}", roleId);
        // 调用权限服务查询权限树
        List<PermissionTreeNodeResponse> permissionTree = permissionService.getRolePermissionTree(roleId);
        // 返回成功响应
        return Result.success(permissionTree);
    }
}

