package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostLikeEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子点赞Mapper接口
 * 提供帖子点赞数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PostLikeMapper extends BaseMapper<PostLikeEntity> {

}

