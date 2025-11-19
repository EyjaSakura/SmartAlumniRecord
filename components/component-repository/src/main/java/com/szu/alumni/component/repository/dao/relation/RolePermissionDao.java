package com.szu.alumni.component.repository.dao.relation;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.relation.RolePermissionEntity;

import java.util.List;

/**
 * 角色权限关联表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface RolePermissionDao extends IService<RolePermissionEntity> {
    
    /**
     * 根据角色ID查询权限ID列表
     * 
     * @param roleId 角色ID
     * @return 权限ID列表
     */
    List<Long> listPermissionIdsByRoleId(Long roleId);
    
    /**
     * 根据权限ID查询角色ID列表
     * 
     * @param permissionId 权限ID
     * @return 角色ID列表
     */
    List<Long> listRoleIdsByPermissionId(Long permissionId);
    
    /**
     * 删除角色的所有权限关联
     * 
     * @param roleId 角色ID
     * @return 是否成功
     */
    boolean deleteByRoleId(Long roleId);

    /**
     * 删除权限的所有角色关联
     *
     * @param allPermissionIds 所有权限ID
     * @return 是否成功
     */
    void deleteByPermissionIds(List<Long> allPermissionIds);


    /**
     * 批量删除角色权限关联
     * @param roleId
     * @param permissionIds
     */
    Boolean removeByRoleIdAndPermissionIds(Long roleId, List<Long> permissionIds);

    /**
     * 根据角色ID查询角色-权限挂关联ID列表
     * @param roleId
     * @return
     */
    List<Long> listIdsByRoleId(Long roleId);

    /**
     * 根据角色ID列表查询权限ID列表
     * @param roleIds
     * @return
     */
    List<Long> listPermissionIdsByRoleIds(List<Long> roleIds);
}

