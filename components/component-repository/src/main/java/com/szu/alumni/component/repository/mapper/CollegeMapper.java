package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.college.CollegeEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学院Mapper接口
 * 提供学院数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface CollegeMapper extends BaseMapper<CollegeEntity> {

}

