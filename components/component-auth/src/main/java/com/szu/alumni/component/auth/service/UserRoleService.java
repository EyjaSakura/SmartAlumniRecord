package com.szu.alumni.component.auth.service;

import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.dto.user.request.AssignRolesRequest;
import com.szu.alumni.component.common.dto.user.request.RemoveRolesRequest;
import com.szu.alumni.component.common.dto.user.request.UpdateUserRolesRequest;

import java.util.List;

/**
 * 用户角色服务接口
 * 提供用户-角色关联管理相关的业务功能
 * 
 * @author SmartAlumniRecord
 */
public interface UserRoleService {

    /**
     * 给用户分配角色
     * 添加用户的角色（不会删除原有角色）
     * 
     * @param request 分配角色请求
     * @return 是否成功
     */
    Boolean assignRoles(AssignRolesRequest request);

    /**
     * 移除用户角色
     * 移除用户的指定角色
     * 
     * @param request 移除角色请求
     * @return 是否成功
     */
    Boolean removeRoles(RemoveRolesRequest request);

    /**
     * 更新用户角色（覆盖式更新）
     * 先清空用户现有角色，再分配新角色
     * 
     * @param userId 用户ID
     * @param request 更新用户角色请求
     * @return 是否成功
     */
    Boolean updateUserRoles(Long userId, UpdateUserRolesRequest request);

    /**
     * 查询用户角色列表
     * 获取用户拥有的所有角色
     * 
     * @param userId 用户ID
     * @return 角色列表
     */
    List<RoleResponse> getUserRoles(Long userId);
}

