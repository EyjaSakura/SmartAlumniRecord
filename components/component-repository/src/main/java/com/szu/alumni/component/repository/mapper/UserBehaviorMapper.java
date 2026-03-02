package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.recommend.UserBehaviorEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户行为记录Mapper接口
 * 提供用户行为记录的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface UserBehaviorMapper extends BaseMapper<UserBehaviorEntity> {

}
