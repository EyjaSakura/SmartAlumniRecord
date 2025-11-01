package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.user.UserEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 * 提供用户数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {

}

