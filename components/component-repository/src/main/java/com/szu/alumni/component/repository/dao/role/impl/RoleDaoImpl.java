package com.szu.alumni.component.repository.dao.role.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.role.request.RoleQueryRequest;
import com.szu.alumni.component.common.entity.role.RoleEntity;
import com.szu.alumni.component.common.enums.StatusEnum;
import com.szu.alumni.component.repository.dao.role.RoleDao;
import com.szu.alumni.component.repository.mapper.RoleMapper;
import org.springframework.stereotype.Service;

import java.util.List;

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

    @Override
    public Page<RoleEntity> queryRoles(Page<RoleEntity> page, RoleQueryRequest request) {
        // 1. 获取查询参数
        String roleCode = request.getRoleCode();
        String roleName = request.getRoleName();
        Integer status = request.getStatus();
        // 构建查询条件
        LambdaQueryWrapper<RoleEntity> queryWrapper = new LambdaQueryWrapper<RoleEntity>()
                .like(StrUtil.isNotBlank(roleCode), RoleEntity::getRoleCode, roleCode)
                .like(StrUtil.isNotBlank(roleName), RoleEntity::getRoleName, roleName)
                .eq(ObjectUtil.isNotNull(status), RoleEntity::getStatus, status)
                .orderByAsc(RoleEntity::getSortOrder)
                .orderByDesc(RoleEntity::getCreateTime);
        
        // 执行分页查询
        return this.page(page, queryWrapper);
    }

    @Override
    public List<RoleEntity> listAll() {
        return lambdaQuery()
                .eq(RoleEntity::getStatus, StatusEnum.ENABLE.getCode())
                .orderByAsc(RoleEntity::getSortOrder)
                .orderByDesc(RoleEntity::getCreateTime)
                .list();
    }
}

