package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostLikeEntity;

import java.util.List;

/**
 * 帖子点赞表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface PostLikeDao extends IService<PostLikeEntity> {
    
    /**
     * 判断用户是否点赞了某个帖子
     * 
     * @param postId 帖子ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    boolean existsByPostIdAndUserId(Long postId, Long userId);
    
    /**
     * 删除点赞记录（取消点赞）
     * 
     * @param postId 帖子ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean deleteByPostIdAndUserId(Long postId, Long userId);
    
    /**
     * 查询帖子的点赞数
     * 
     * @param postId 帖子ID
     * @return 点赞数
     */
    long countByPostId(Long postId);
    
    /**
     * 查询用户点赞的帖子ID列表
     * 
     * @param userId 用户ID
     * @return 帖子ID列表
     */
    List<Long> listPostIdsByUserId(Long userId);

    /**
     * 查询帖子点赞的用户ID列表
     * @param PostId 帖子ID
     * @return 用户ID列表
     */
    List<Long> listUserIdsByPostId(Long PostId);
}

