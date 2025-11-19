package com.szu.alumni.component.repository.dao.role;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.role.request.RoleQueryRequest;
import com.szu.alumni.component.common.entity.role.RoleEntity;

import java.util.List;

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

    /**
     * 分页查询角色列表
     * 支持角色编码、角色名称模糊查询，状态筛选
     * @return 分页结果
     */
    Page<RoleEntity> queryRoles(Page<RoleEntity> page, RoleQueryRequest request);

    /**
     * 获取所有角色
     * @return
     */
    List<RoleEntity> listAll();
}

