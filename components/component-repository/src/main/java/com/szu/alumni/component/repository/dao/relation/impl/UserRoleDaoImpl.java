package com.szu.alumni.component.repository.dao.relation.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.relation.UserRoleEntity;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import com.szu.alumni.component.repository.mapper.UserRoleMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户角色关联表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class UserRoleDaoImpl extends ServiceImpl<UserRoleMapper, UserRoleEntity> implements UserRoleDao {
    
    @Override
    public List<Long> listRoleIdsByUserId(Long userId) {
        // 根据用户ID查询角色ID列表
        return lambdaQuery()
                .eq(UserRoleEntity::getUserId, userId)
                .list()
                .stream()
                .map(UserRoleEntity::getRoleId)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Long> listUserIdsByRoleId(Long roleId) {
        // 根据角色ID查询用户ID列表
        return lambdaQuery()
                .eq(UserRoleEntity::getRoleId, roleId)
                .list()
                .stream()
                .map(UserRoleEntity::getUserId)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean deleteByUserId(Long userId) {
        // 删除用户的所有角色关联
        return lambdaUpdate()
                .eq(UserRoleEntity::getUserId, userId)
                .remove();
    }

    @Override
    public void deleteByRoleId(Long roleId) {
        lambdaUpdate()
                .eq(UserRoleEntity::getRoleId, roleId)
                .remove();
    }
}

