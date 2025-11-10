package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.relation.UserClassEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户班级关联Mapper接口
 * 提供用户班级关联数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface UserClassMapper extends BaseMapper<UserClassEntity> {

}

