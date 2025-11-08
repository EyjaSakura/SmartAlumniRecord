package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostCommentEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子评论Mapper接口
 * 提供帖子评论数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PostCommentMapper extends BaseMapper<PostCommentEntity> {

}

