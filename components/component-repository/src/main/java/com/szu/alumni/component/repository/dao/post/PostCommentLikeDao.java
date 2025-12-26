package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostCommentLikeEntity;

import java.util.List;

/**
 * 评论点赞表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface PostCommentLikeDao extends IService<PostCommentLikeEntity> {
    
    /**
     * 判断用户是否点赞了某条评论
     * 
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    boolean existsByCommentIdAndUserId(Long commentId, Long userId);
    
    /**
     * 删除点赞记录（取消点赞）
     * 
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean deleteByCommentIdAndUserId(Long commentId, Long userId);
    
    /**
     * 查询评论的点赞数
     * 
     * @param commentId 评论ID
     * @return 点赞数
     */
    long countByCommentId(Long commentId);
    
    /**
     * 查询用户点赞的评论ID列表
     * 
     * @param userId 用户ID
     * @return 评论ID列表
     */
    List<Long> listCommentIdsByUserId(Long userId);

    /**
     * 查询评论点赞的用户ID列表
     * 
     * @param commentId 评论ID
     * @return 用户ID列表
     */
    List<Long> listUserIdsByCommentId(Long commentId);
}

