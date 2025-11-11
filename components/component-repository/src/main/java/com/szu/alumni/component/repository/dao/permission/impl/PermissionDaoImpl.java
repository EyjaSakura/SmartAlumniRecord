package com.szu.alumni.component.repository.dao.permission.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.permission.PermissionEntity;
import com.szu.alumni.component.repository.dao.permission.PermissionDao;
import com.szu.alumni.component.repository.mapper.PermissionMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;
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
    
    @Override
    public List<PermissionEntity> listByIdsAndStatus(Collection<Long> permissionIds, Integer status) {
        // 根据权限ID集合和状态查询权限列表
        return lambdaQuery()
                .in(PermissionEntity::getId, permissionIds)
                .eq(PermissionEntity::getStatus, status)
                .orderByAsc(PermissionEntity::getSortOrder)
                .list();
    }
    
    @Override
    public List<PermissionEntity> listAllOrderByParentIdAndSortOrder() {
        // 查询所有权限列表（按父ID和排序字段排序）
        return lambdaQuery()
                .orderByAsc(PermissionEntity::getParentId)
                .orderByAsc(PermissionEntity::getSortOrder)
                .list();
    }
    
    @Override
    public List<PermissionEntity> listAllOrderBySortOrder() {
        // 查询所有权限列表（按排序字段排序）
        return lambdaQuery()
                .orderByAsc(PermissionEntity::getSortOrder)
                .list();
    }
    
    @Override
    public Page<PermissionEntity> pageQuery(Page<PermissionEntity> page, LambdaQueryWrapper<PermissionEntity> wrapper) {
        // 分页查询权限列表
        return page(page, wrapper);
    }
}

