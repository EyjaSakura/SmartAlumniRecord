package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 班级Mapper接口
 * 提供班级数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface ClassMapper extends BaseMapper<ClassEntity> {

}

