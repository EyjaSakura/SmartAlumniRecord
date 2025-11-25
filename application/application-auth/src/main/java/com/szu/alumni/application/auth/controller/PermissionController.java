package com.szu.alumni.application.auth.controller;

import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.application.auth.service.PermissionService;
import com.szu.alumni.component.common.dto.auth.response.PermissionTreeNodeResponse;
import com.szu.alumni.component.common.dto.permission.request.CreatePermissionRequest;
import com.szu.alumni.component.common.dto.permission.request.PermissionQueryRequest;
import com.szu.alumni.component.common.dto.permission.request.UpdatePermissionRequest;
import com.szu.alumni.component.common.dto.permission.response.PermissionResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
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
 * 只负责权限本身的CRUD操作
 * 
 * 注意：
 * - 角色-权限关联管理已移至 RoleController
 * - 用户-权限查询已移至 UserController
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/auth/permission")
@RequiredArgsConstructor
@RequirePermission("permission")
@Tag(name = "权限管理", description = "权限CRUD管理接口")
public class PermissionController {

    private final PermissionService permissionService;

    /**
     * 创建权限
     * 添加新的权限到系统中
     *
     * @param request 创建权限请求
     * @return 权限响应
     */
    @PostMapping
    @Operation(summary = "创建权限", description = "[permission:create] 添加新的权限到系统中")
    @RequirePermission("permission:create")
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
    @Operation(summary = "更新权限", description = "[permission:update] 修改已有权限的信息")
    @RequirePermission("permission:update")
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
    @Operation(summary = "删除权限", description = "[permission:delete] 删除指定ID的权限，会同时删除其所有子权限")
    @RequirePermission("permission:delete")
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
    @Operation(summary = "查询权限详情", description = "[permission:view] 获取指定ID的权限详细信息")
    @RequirePermission("permission:view")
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
    @Operation(summary = "分页查询权限", description = "[permission:query] 根据条件分页查询权限列表")
    @RequirePermission("permission:query")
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
    @Operation(summary = "查询所有权限", description = "[permission:list] 获取所有权限，不分页")
    @RequirePermission("permission:list")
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
    @Operation(summary = "查询权限树", description = "[permission:tree] 获取所有权限的树形结构，不论状态")
    @RequirePermission("permission:tree")
    public Result<List<PermissionTreeNodeResponse>> getAllPermissionTree() {
        log.info("查询所有权限树");
        // 调用权限服务查询所有权限树
        List<PermissionTreeNodeResponse> result = permissionService.getAllPermissionTree();
        // 返回成功响应
        return Result.success(result);
    }
}

