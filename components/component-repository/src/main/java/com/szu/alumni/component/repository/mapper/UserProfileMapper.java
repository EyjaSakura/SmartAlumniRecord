package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.recommend.UserProfileEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户画像Mapper接口
 * 提供用户画像数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfileEntity> {

}
