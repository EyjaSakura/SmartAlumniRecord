package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostCommentEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 帖子评论Mapper接口
 * 提供帖子评论数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PostCommentMapper extends BaseMapper<PostCommentEntity> {

    /**
     * 增加评论点赞数
     * 
     * @param commentId 评论ID
     * @return 影响行数
     */
    @Update("UPDATE tb_post_comment SET like_count = like_count + 1 WHERE id = #{commentId}")
    int increaseLikeCount(@Param("commentId") Long commentId);

    /**
     * 减少评论点赞数（确保不小于0）
     * 
     * @param commentId 评论ID
     * @return 影响行数
     */
    @Update("UPDATE tb_post_comment SET like_count = CASE WHEN like_count > 0 THEN like_count - 1 ELSE 0 END WHERE id = #{commentId}")
    int decreaseLikeCount(@Param("commentId") Long commentId);
}

