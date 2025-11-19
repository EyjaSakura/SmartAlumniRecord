package com.szu.alumni.component.repository.dao.relation.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.relation.RolePermissionEntity;
import com.szu.alumni.component.repository.dao.relation.RolePermissionDao;
import com.szu.alumni.component.repository.mapper.RolePermissionMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色权限关联表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class RolePermissionDaoImpl extends ServiceImpl<RolePermissionMapper, RolePermissionEntity> implements RolePermissionDao {
    
    @Override
    public List<Long> listPermissionIdsByRoleId(Long roleId) {
        // 根据角色ID查询权限ID列表
        return lambdaQuery()
                .eq(RolePermissionEntity::getRoleId, roleId)
                .list()
                .stream()
                .map(RolePermissionEntity::getPermissionId)
                .toList();
    }
    
    @Override
    public List<Long> listRoleIdsByPermissionId(Long permissionId) {
        // 根据权限ID查询角色ID列表
        return lambdaQuery()
                .eq(RolePermissionEntity::getPermissionId, permissionId)
                .list()
                .stream()
                .map(RolePermissionEntity::getRoleId)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean deleteByRoleId(Long roleId) {
        // 删除角色的所有权限关联
        return lambdaUpdate()
                .eq(RolePermissionEntity::getRoleId, roleId)
                .remove();
    }

    @Override
    public void deleteByPermissionIds(List<Long> allPermissionIds) {
        lambdaUpdate()
                .in(RolePermissionEntity::getPermissionId, allPermissionIds)
                .remove();
    }

    @Override
    public Boolean removeByRoleIdAndPermissionIds(Long roleId, List<Long> permissionIds) {
        return lambdaUpdate()
                .eq(RolePermissionEntity::getRoleId, roleId)
                .in(RolePermissionEntity::getPermissionId, permissionIds)
                .remove();
    }

    @Override
    public List<Long> listIdsByRoleId(Long roleId) {
        // 根据角色ID查询权限ID列表
        return lambdaQuery()
                .eq(RolePermissionEntity::getRoleId, roleId)
                .list()
                .stream()
                .map(RolePermissionEntity::getId)
                .toList();
    }

    @Override
    public List<Long> listPermissionIdsByRoleIds(List<Long> roleIds) {
        return lambdaQuery()
                .in(RolePermissionEntity::getRoleId, roleIds)
                .list()
                .stream()
                .map(RolePermissionEntity::getPermissionId)
                .distinct()
                .toList();
    }
}

