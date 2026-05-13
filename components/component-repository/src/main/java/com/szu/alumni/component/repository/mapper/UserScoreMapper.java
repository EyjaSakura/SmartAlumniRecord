package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.score.UserScoreEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户积分 Mapper 接口
 * 提供用户积分数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface UserScoreMapper extends BaseMapper<UserScoreEntity> {

}
