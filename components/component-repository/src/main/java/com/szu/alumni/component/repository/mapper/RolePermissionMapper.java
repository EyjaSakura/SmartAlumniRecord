package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.relation.RolePermissionEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色权限关联Mapper接口
 * 提供角色权限关联数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermissionEntity> {

}

