package com.szu.alumni.component.repository.dao.role.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.role.RoleEntity;
import com.szu.alumni.component.repository.dao.role.RoleDao;
import com.szu.alumni.component.repository.mapper.RoleMapper;
import org.springframework.stereotype.Service;

/**
 * 角色表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class RoleDaoImpl extends ServiceImpl<RoleMapper, RoleEntity> implements RoleDao {
    
    @Override
    public RoleEntity getOneByRoleCode(String roleCode) {
        // 根据角色编码查询角色
        return lambdaQuery()
                .eq(RoleEntity::getRoleCode, roleCode)
                .one();
    }
    
    @Override
    public boolean existsByRoleCode(String roleCode) {
        // 查询角色编码是否存在
        return lambdaQuery()
                .eq(RoleEntity::getRoleCode, roleCode)
                .exists();
    }
}

