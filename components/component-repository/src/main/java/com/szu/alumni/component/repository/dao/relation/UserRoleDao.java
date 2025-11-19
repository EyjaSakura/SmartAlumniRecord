package com.szu.alumni.component.repository.dao.relation;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.relation.UserRoleEntity;

import java.util.List;

/**
 * 用户角色关联表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface UserRoleDao extends IService<UserRoleEntity> {
    
    /**
     * 根据用户ID查询角色ID列表
     * 
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> listRoleIdsByUserId(Long userId);
    
    /**
     * 根据角色ID查询用户ID列表
     * 
     * @param roleId 角色ID
     * @return 用户ID列表
     */
    List<Long> listUserIdsByRoleId(Long roleId);
    
    /**
     * 删除用户的所有角色关联
     * 
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean deleteByUserId(Long userId);

    /**
     * 删除角色的所有用户关联
     * @param roleId
     */
    void deleteByRoleId(Long roleId);
}

