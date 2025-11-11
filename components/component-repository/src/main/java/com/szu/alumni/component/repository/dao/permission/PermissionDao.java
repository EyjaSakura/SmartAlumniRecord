package com.szu.alumni.component.repository.dao.permission;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.permission.PermissionEntity;

import java.util.Collection;
import java.util.List;

/**
 * 权限表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface PermissionDao extends IService<PermissionEntity> {
    
    /**
     * 根据权限编码查询权限
     * 
     * @param permissionCode 权限编码
     * @return 权限实体
     */
    PermissionEntity getOneByPermissionCode(String permissionCode);
    
    /**
     * 根据父权限ID查询子权限列表
     * 
     * @param parentId 父权限ID
     * @return 权限列表
     */
    List<PermissionEntity> listByParentId(Long parentId);
    
    /**
     * 根据权限ID集合和状态查询权限列表（启用状态）
     * 
     * @param permissionIds 权限ID集合
     * @param status 状态
     * @return 权限列表
     */
    List<PermissionEntity> listByIdsAndStatus(Collection<Long> permissionIds, Integer status);
    
    /**
     * 查询所有权限列表（按父ID和排序字段排序）
     * 
     * @return 权限列表
     */
    List<PermissionEntity> listAllOrderByParentIdAndSortOrder();
    
    /**
     * 查询所有权限列表（按排序字段排序）
     * 
     * @return 权限列表
     */
    List<PermissionEntity> listAllOrderBySortOrder();
    
    /**
     * 分页查询权限列表（带条件）
     * 
     * @param page 分页对象
     * @param wrapper 查询条件
     * @return 分页结果
     */
    Page<PermissionEntity> pageQuery(Page<PermissionEntity> page, LambdaQueryWrapper<PermissionEntity> wrapper);
}

