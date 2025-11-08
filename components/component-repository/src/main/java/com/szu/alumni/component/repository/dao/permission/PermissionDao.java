package com.szu.alumni.component.repository.dao.permission;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.permission.PermissionEntity;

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
}

