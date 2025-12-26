package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.post.request.PostQueryRequest;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;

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
     * 分页查询帖子列表（支持多种筛选和排序）
     * 使用 MyBatis-Plus 的 Page 进行分页查询
     *
     * @param page               分页对象
     * @param request            查询条件对象
     * @param postStatusEnumList 帖子状态列表
     * @return 分页结果
     */
    Page<PostEntity> pagePosts(Page<PostEntity> page, PostQueryRequest request, List<PostStatusEnum> postStatusEnumList);
    
    /**
     * 分页查询用户发布的帖子列表（只查正常状态的帖子）
     * 
     * @param page 分页对象
     * @param userId 用户ID
     * @return 分页结果
     */
    Page<PostEntity> pageUserPublishedPosts(Page<PostEntity> page, Long userId);

    /**
     * 更新帖子点赞数（从 Redis 同步）
     * 
     * @param postId 帖子ID
     * @param likeCount 点赞数
     * @return 是否成功
     */
    boolean updateLikeCount(Long postId, Integer likeCount);
    
    /**
     * 更新帖子浏览量（从 Redis 同步）
     * 
     * @param postId 帖子ID
     * @param viewCount 浏览量
     * @return 是否成功
     */
    boolean updateViewCount(Long postId, Integer viewCount);

    /**
     * 帖子评论数加1
     *
     * @param postId 帖子ID
     */
    void increaseCommentCount(Long postId);

    /**
     * 帖子评论数减1
     *
     * @param postId 帖子ID
     */
    void decreaseCommentCount(Long postId);

    // ==================== 冷帖直接操作数据库的方法 ====================

    /**
     * 帖子点赞数+1（冷帖直接操作数据库）
     * 
     * @param postId 帖子ID
     */
    void increaseLikeCountDirectly(Long postId);

    /**
     * 帖子点赞数-1（冷帖直接操作数据库，确保不小于0）
     * 
     * @param postId 帖子ID
     */
    void decreaseLikeCountDirectly(Long postId);

    /**
     * 帖子浏览量+1（冷帖直接操作数据库）
     * 
     * @param postId 帖子ID
     */
    void increaseViewCountDirectly(Long postId);

    /**
     * 查询帖子的点赞数（直接从数据库）
     * 
     * @param postId 帖子ID
     * @return 点赞数
     */
    Integer getLikeCountDirectly(Long postId);

    /**
     * 查询帖子的浏览量（直接从数据库）
     * 
     * @param postId 帖子ID
     * @return 浏览量
     */
    Long getViewCountDirectly(Long postId);

    /**
     * 分页查询正常状态的帖子（用于冷热判断，只查询必要字段）
     * 只查询字段：id、likeCount、commentCount、viewCount
     * 
     * @param page 分页对象
     * @return 分页结果
     */
    Page<PostEntity> pageNormalPostsForHeatCheck(Page<PostEntity> page);
    
}

