package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.recommend.RecommendCacheEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 推荐缓存Mapper接口
 * 提供推荐缓存数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface RecommendCacheMapper extends BaseMapper<RecommendCacheEntity> {

}
