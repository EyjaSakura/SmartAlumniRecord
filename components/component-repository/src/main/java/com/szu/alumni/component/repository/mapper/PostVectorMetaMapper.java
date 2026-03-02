package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.recommend.PostVectorMetaEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子向量元数据Mapper接口
 * 提供帖子向量元数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PostVectorMetaMapper extends BaseMapper<PostVectorMetaEntity> {

}
