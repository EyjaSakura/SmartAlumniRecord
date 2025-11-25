package com.szu.alumni.application.auth.service;

import com.szu.alumni.component.common.dto.role.request.CreateRoleRequest;
import com.szu.alumni.component.common.dto.role.request.RoleQueryRequest;
import com.szu.alumni.component.common.dto.role.request.UpdateRoleRequest;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.dto.page.PageResult;

import java.util.List;

/**
 * 角色服务接口
 * 提供角色管理相关的业务功能
 * 
 * @author SmartAlumniRecord
 */
public interface RoleService {

    /**
     * 创建角色
     * 添加新的角色到系统中
     * 
     * @param request 创建角色请求
     * @return 角色响应
     */
    RoleResponse createRole(CreateRoleRequest request);

    /**
     * 更新角色
     * 修改已有角色的信息
     * 
     * @param request 更新角色请求
     * @return 角色响应
     */
    RoleResponse updateRole(UpdateRoleRequest request);

    /**
     * 删除角色
     * 删除指定ID的角色（软删除），同时删除角色关联的权限和用户关系
     * 
     * @param roleId 角色ID
     * @return 是否成功
     */
    Boolean deleteRole(Long roleId);

    /**
     * 根据ID查询角色详情
     * 获取指定ID的角色详细信息
     * 
     * @param roleId 角色ID
     * @return 角色响应
     */
    RoleResponse getRoleById(Long roleId);

    /**
     * 分页查询角色列表
     * 根据条件分页查询角色列表
     * 
     * @param request 查询请求
     * @return 分页结果
     */
    PageResult<RoleResponse> queryRoles(RoleQueryRequest request);

    /**
     * 查询所有角色列表（不分页）
     * 获取所有启用状态的角色
     * 
     * @return 角色列表
     */
    List<RoleResponse> listAllRoles();
}

