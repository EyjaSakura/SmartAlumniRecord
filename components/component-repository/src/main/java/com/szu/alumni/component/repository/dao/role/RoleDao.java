package com.szu.alumni.component.repository.dao.role;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.role.RoleEntity;

/**
 * 角色表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface RoleDao extends IService<RoleEntity> {
    
    /**
     * 根据角色编码查询角色
     * 
     * @param roleCode 角色编码
     * @return 角色实体
     */
    RoleEntity getOneByRoleCode(String roleCode);
    
    /**
     * 根据角色编码查询角色是否存在
     * 
     * @param roleCode 角色编码
     * @return 是否存在
     */
    boolean existsByRoleCode(String roleCode);
}

