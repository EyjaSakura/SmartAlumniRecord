package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostLikeEntity;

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
     * @return 是否点赞
     */
    boolean existsByPostIdAndUserId(Long postId, Long userId);
    
    /**
     * 删除点赞记录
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
}

