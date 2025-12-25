package com.szu.alumni.application.community.strategy.post;

import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.enums.PostHeadEnum;

/**
 * 帖子执行器策略接口
 * 定义冷帖和热帖的不同处理逻辑
 * 
 * @author SmartAlumniRecord
 */
public interface PostExecutor {

    /**
     * 获取帖子类型标识（冷帖/热帖）
     * 
     * @return 帖子类型
     */
    PostHeadEnum getPostHead();

    /**
     * 查询帖子详情
     *
     * @param postId 帖子ID
     * @param userId
     * @return 帖子详情
     */
    PostDetailResponse getPostDetail(Long postId, Long userId);

    /**
     * 点赞帖子
     * 
     * @param postId 帖子ID
     * @param userId 用户ID
     */
    void likePost(Long postId, Long userId);

    /**
     * 取消点赞
     * 
     * @param postId 帖子ID
     * @param userId 用户ID
     */
    void unlikePost(Long postId, Long userId);

    /**
     * 增加帖子浏览量
     *
     * @param postId 帖子ID
     * @param userId 用户ID
     * @return 帖子浏览量
     */
    Long increaseViewCount(Long postId, Long userId);
}
