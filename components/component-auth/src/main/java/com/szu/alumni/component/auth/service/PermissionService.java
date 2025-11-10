package com.szu.alumni.component.auth.service;

import com.szu.alumni.component.common.dto.auth.response.PermissionTreeNodeResponse;

import java.util.List;
import java.util.Set;

/**
 * 权限服务接口
 * 提供权限管理相关的业务逻辑
 * 
 * @author SmartAlumniRecord
 */
public interface PermissionService {

    /**
     * 给角色授权
     * 将指定的权限分配给角色
     * 
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 是否成功
     */
    Boolean grantPermissionsToRole(Long roleId, List<Long> permissionIds);

    /**
     * 给角色取消授权
     * 移除角色的指定权限
     * 
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 是否成功
     */
    Boolean revokePermissionsFromRole(Long roleId, List<Long> permissionIds);

    /**
     * 查询角色权限树
     * 获取角色拥有的所有权限，以树形结构返回
     * 
     * @param roleId 角色ID
     * @return 权限树节点列表
     */
    List<PermissionTreeNodeResponse> getRolePermissionTree(Long roleId);

    /**
     * 根据用户ID查询权限树
     * 获取用户所有角色拥有的权限，以树形结构返回
     * 
     * @param userId 用户ID
     * @return 权限树节点列表
     */
    List<PermissionTreeNodeResponse> getUserPermissionTree(Long userId);

    /**
     * 通过权限树获取所有权限标识字符串
     * 递归遍历权限树，提取所有 permissionCode，用英文逗号连接
     * 
     * @param permissionTree 权限树节点列表
     * @return 权限标识字符串，用英文逗号分隔（如："post:create,post:update,user:list"）
     */
    Set<String> getPermissionsByPermissionTree(List<PermissionTreeNodeResponse> permissionTree);

    /**
     * userId获取权限标识字符串
     */
    Set<String> getPermissionsByUserId(Long userId);

    /**
     * 判断用户是否拥有任意权限
     * @param userId
     * @param permissionCodes
     * @return
     */
    boolean hasAnyPermission(Long userId, String[] permissionCodes);

    boolean hasAllPermissions(Long userId, String[] permissionCodes);
}

