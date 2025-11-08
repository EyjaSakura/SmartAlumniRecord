package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.relation.UserFollowEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户关注Mapper接口
 * 提供用户关注数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface UserFollowMapper extends BaseMapper<UserFollowEntity> {

}

