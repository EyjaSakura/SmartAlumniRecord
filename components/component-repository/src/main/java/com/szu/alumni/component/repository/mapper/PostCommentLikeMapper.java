package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostCommentLikeEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评论点赞Mapper接口
 * 提供评论点赞数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PostCommentLikeMapper extends BaseMapper<PostCommentLikeEntity> {
}

