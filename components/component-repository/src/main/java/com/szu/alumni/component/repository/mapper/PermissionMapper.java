package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.permission.PermissionEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 权限Mapper接口
 * 提供权限数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PermissionMapper extends BaseMapper<PermissionEntity> {

}

