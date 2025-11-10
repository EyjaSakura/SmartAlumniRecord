package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.role.RoleEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色Mapper接口
 * 提供角色数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface RoleMapper extends BaseMapper<RoleEntity> {

}

