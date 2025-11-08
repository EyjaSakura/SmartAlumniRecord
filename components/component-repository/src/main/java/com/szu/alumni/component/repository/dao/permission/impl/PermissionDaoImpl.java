package com.szu.alumni.component.repository.dao.permission.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.permission.PermissionEntity;
import com.szu.alumni.component.repository.dao.permission.PermissionDao;
import com.szu.alumni.component.repository.mapper.PermissionMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 权限表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class PermissionDaoImpl extends ServiceImpl<PermissionMapper, PermissionEntity> implements PermissionDao {
    
    @Override
    public PermissionEntity getOneByPermissionCode(String permissionCode) {
        // 根据权限编码查询权限
        return lambdaQuery()
                .eq(PermissionEntity::getPermissionCode, permissionCode)
                .one();
    }
    
    @Override
    public List<PermissionEntity> listByParentId(Long parentId) {
        // 根据父权限ID查询子权限列表
        return lambdaQuery()
                .eq(PermissionEntity::getParentId, parentId)
                .orderByAsc(PermissionEntity::getSortOrder)
                .list();
    }
}

