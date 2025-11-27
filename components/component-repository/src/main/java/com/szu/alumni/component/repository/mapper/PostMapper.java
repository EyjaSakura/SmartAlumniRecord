package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 帖子Mapper接口
 * 提供帖子数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PostMapper extends BaseMapper<PostEntity> {

    /**
     * 增加帖子点赞数
     * 
     * @param postId 帖子ID
     * @return 影响行数
     */
    @Update("UPDATE tb_post SET like_count = like_count + 1 WHERE id = #{postId}")
    int increaseLikeCount(@Param("postId") Long postId);

    /**
     * 减少帖子点赞数（确保不小于0）
     * 
     * @param postId 帖子ID
     * @return 影响行数
     */
    @Update("UPDATE tb_post SET like_count = CASE WHEN like_count > 0 THEN like_count - 1 ELSE 0 END WHERE id = #{postId}")
    int decreaseLikeCount(@Param("postId") Long postId);

    /**
     * 增加帖子评论数
     * 
     * @param postId 帖子ID
     * @return 影响行数
     */
    @Update("UPDATE tb_post SET comment_count = comment_count + 1 WHERE id = #{postId}")
    int increaseCommentCount(@Param("postId") Long postId);

    /**
     * 减少帖子评论数（确保不小于0）
     * 
     * @param postId 帖子ID
     * @return 影响行数
     */
    @Update("UPDATE tb_post SET comment_count = CASE WHEN comment_count > 0 THEN comment_count - 1 ELSE 0 END WHERE id = #{postId}")
    int decreaseCommentCount(@Param("postId") Long postId);

    /**
     * 增加帖子分享数
     * 
     * @param postId 帖子ID
     * @return 影响行数
     */
    @Update("UPDATE tb_post SET share_count = share_count + 1 WHERE id = #{postId}")
    int increaseShareCount(@Param("postId") Long postId);

    /**
     * 增加帖子浏览次数
     * 
     * @param postId 帖子ID
     * @return 影响行数
     */
    @Update("UPDATE tb_post SET view_count = view_count + 1 WHERE id = #{postId}")
    int increaseViewCount(@Param("postId") Long postId);
}

