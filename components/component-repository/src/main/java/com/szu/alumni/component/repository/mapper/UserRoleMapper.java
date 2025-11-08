package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.relation.UserRoleEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联Mapper接口
 * 提供用户角色关联数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRoleEntity> {

}

