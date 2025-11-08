package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.activity.ActivityEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 活动Mapper接口
 * 提供活动数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface ActivityMapper extends BaseMapper<ActivityEntity> {

}

