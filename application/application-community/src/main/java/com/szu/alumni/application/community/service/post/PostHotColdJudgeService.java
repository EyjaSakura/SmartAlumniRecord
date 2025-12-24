package com.szu.alumni.application.community.service.post;

import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostHeadEnum;

/**
 * 帖子冷热判断服务
 * 负责判断帖子是否达到热帖标准
 * 
 * @author SmartAlumniRecord
 */
public interface PostHotColdJudgeService {

    /**
     * 判断帖子是否为热帖
     * 
     * @param post 帖子实体
     * @return 帖子类型（冷帖/热帖）
     */
    PostHeadEnum judgePostHeat(PostEntity post);

    /**
     * 检查帖子是否满足热帖条件
     * 
     * @param post 帖子实体
     * @return 是否为热帖
     */
    boolean isHotPost(PostEntity post);

    /**
     * 将帖子标记为热帖（存入Redis Bitmap）
     * 
     * @param postId 帖子ID
     */
    void markAsHotPost(Long postId);

    /**
     * 将帖子标记为冷帖（从Redis Bitmap移除）
     * 
     * @param postId 帖子ID
     */
    void markAsColdPost(Long postId);

    /**
     * 检查帖子在Redis中是否被标记为热帖
     * 
     * @param postId 帖子ID
     * @return 是否为热帖
     */
    boolean isMarkedAsHotPost(Long postId);
}

