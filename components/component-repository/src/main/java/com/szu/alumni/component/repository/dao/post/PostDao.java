package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostEntity;

import java.util.List;

/**
 * 帖子表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface PostDao extends IService<PostEntity> {
    
    /**
     * 根据用户ID查询帖子列表（只查正常状态的帖子）
     * 
     * @param userId 用户ID
     * @return 帖子列表
     */
    List<PostEntity> listByUserId(Long userId);
    
    /**
     * 根据班级ID查询帖子列表（只查正常状态的帖子，置顶帖子在前）
     * 
     * @param classId 班级ID
     * @return 帖子列表
     */
    List<PostEntity> listByClassId(Long classId);
    
    /**
     * 帖子点赞数+1
     * 
     * @param postId 帖子ID
     * @return 是否成功
     */
    boolean increaseLikeCount(Long postId);
    
    /**
     * 帖子点赞数-1（确保不小于0）
     * 
     * @param postId 帖子ID
     * @return 是否成功
     */
    boolean decreaseLikeCount(Long postId);
    
    /**
     * 帖子评论数+1
     * 
     * @param postId 帖子ID
     * @return 是否成功
     */
    boolean increaseCommentCount(Long postId);
    
    /**
     * 帖子评论数-1（确保不小于0）
     * 
     * @param postId 帖子ID
     * @return 是否成功
     */
    boolean decreaseCommentCount(Long postId);
    
    /**
     * 帖子分享数+1
     * 
     * @param postId 帖子ID
     * @return 是否成功
     */
    boolean increaseShareCount(Long postId);
    
    /**
     * 帖子浏览次数+1
     * 
     * @param postId 帖子ID
     * @return 是否成功
     */
    boolean increaseViewCount(Long postId);
}

